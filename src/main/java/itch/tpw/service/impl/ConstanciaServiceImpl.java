package itch.tpw.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import itch.tpw.client.AsistenciaClient;
import itch.tpw.client.EventoClient;
import itch.tpw.client.InscripcionClient;
import itch.tpw.client.UsuarioClient;
import itch.tpw.dto.ConstanciaDto;
import itch.tpw.dto.EventoDto;
import itch.tpw.dto.UsuarioDto;
import itch.tpw.entity.Constancia;
import itch.tpw.entity.PlantillaConstancia;
import itch.tpw.mapper.ConstanciaMapper;
import itch.tpw.repository.ConstanciaRepository;
import itch.tpw.service.ConstanciaService;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class ConstanciaServiceImpl implements ConstanciaService {

    private ConstanciaRepository constanciaRepository;
    private EventoClient eventoClient;
    private UsuarioClient usuarioClient;
    private InscripcionClient inscripcionClient;
    private AsistenciaClient asistenciaClient;
    private PlantillaUsada plantillaUsada;
    //porcentaje minimo que define el organizador para cada evento
    private ConfiguracionConstanciaService configuracionService;

    @Override
    public ConstanciaDto createConstancia(ConstanciaDto constanciaDto) {
    	UsuarioDto usuario = usuarioClient.obtenerUsuario(constanciaDto.getEstudianteId());
    	PlantillaConstancia plantilla = plantillaUsada.tipoPlantilla(usuario.getTipoUsuario());
    	
    	Double porcentaje = validarElegibilidad(constanciaDto.getEventoId(), 
    			constanciaDto.getEstudianteId(), plantilla);
    	
    	Optional<Constancia> existente = constanciaRepository
                .findByEventoIdAndEstudianteId(constanciaDto.getEventoId(), constanciaDto.getEstudianteId());

        if (existente.isPresent()) {
            Constancia constancia = existente.get();

            //si esta vigente no se puede generar otra
            if (constancia.getEstatus() == 1) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "El estudiante ya tiene constancia de este evento con folio: " + constancia.getFolioUnico());
            }

            //si estaba revocada se reactiva con el mismo folio
            constancia.setEstatus(1);
            constancia.setPlantillaUsada(plantilla);
            constancia.setFechaEmision(LocalDateTime.now());
            constancia.setPorcentajeAsistencia(porcentaje);
            return ConstanciaMapper.maptoConstanciaDto(constanciaRepository.save(constancia));
        }

        //construir la nueva constancia
        Constancia constancia = ConstanciaMapper.maptoConstancia(constanciaDto);
        String folio = generarFolio();
        constancia.setId(null);
        constancia.setFolioUnico(folio);
        constancia.setPlantillaUsada(plantilla);
        constancia.setFechaEmision(LocalDateTime.now());
        constancia.setUrlDocumentoPDF("/api/constancias/folio/" + folio + "/pdf");
        constancia.setEstatus(1);
        constancia.setPorcentajeAsistencia(porcentaje);
        return ConstanciaMapper.maptoConstanciaDto(constanciaRepository.save(constancia));
    }

    @Override
    public ConstanciaDto getConstanciaById(Long id) {
        return ConstanciaMapper.maptoConstanciaDto(buscarVigente(id));
    }

    @Override
    public List<ConstanciaDto> getAllConstancias() {
        return constanciaRepository.findByEstatusOrderByFechaEmisionDesc(1).stream()
                .map(ConstanciaMapper::maptoConstanciaDto)
                .collect(Collectors.toList());
    }

    @Override
    public ConstanciaDto getConstanciaByFolio(String folio) {
        Constancia constancia = constanciaRepository
                .findByFolioUnicoAndEstatus(folio.trim().toUpperCase(), 1).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No existe una constancia vigente con el folio: " + folio));
        return ConstanciaMapper.maptoConstanciaDto(constancia);
    }

    @Override
    public List<ConstanciaDto> getConstanciasByEstudiante(Long estudianteId) {
        return constanciaRepository.findByEstudianteIdAndEstatus(estudianteId, 1).stream()
                .map(ConstanciaMapper::maptoConstanciaDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ConstanciaDto> getConstanciasByEvento(Long eventoId) {
        return constanciaRepository.findByEventoIdAndEstatus(eventoId, 1).stream()
                .map(ConstanciaMapper::maptoConstanciaDto)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteConstancia(Long id) {
        Constancia constancia = buscarVigente(id);
        //borrado logico: la constancia queda revocada
        constancia.setEstatus(0);
        constanciaRepository.save(constancia);
    }

    //metodo auxiliar: busca la constancia y valida que este vigente
    private Constancia buscarVigente(Long id) {
        return constanciaRepository.findByIdAndEstatus(id, 1).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "La constancia no existe con el ID: " + id));
    }

    //genera un folio como ITCH-2026-A1B2C3D4
    private String generarFolio() {
        String codigo = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "ITCH-" + LocalDateTime.now().getYear() + "-" + codigo;
    }
    
  //validar que el alumno puede recibir constancia y regresar su porcentaje
    private Double validarElegibilidad(Long eventoId, Long estudianteId, PlantillaConstancia plantilla) {
        //1. el evento existe (si no, el client lanza 404)
        EventoDto evento = eventoClient.obtenerEvento(eventoId);

        //2. el evento ya termino
        if (!"FINALIZADO".equals(evento.getEstado())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Solo se emiten constancias de eventos FINALIZADOS. Estado actual: " + evento.getEstado());
        }

        //ponentes y organizadores no se inscriben ni registran asistencia
        if (plantilla != PlantillaConstancia.PARTICIPACION) {
            return null;
        }

        //3. el alumno estaba inscrito al evento
        boolean inscrito = inscripcionClient.getByEstudiante(estudianteId).stream()
                .anyMatch(i -> eventoId.equals(i.getEventoId()) && "INSCRITO".equals(i.getEstado()));
        if (!inscrito) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El alumno no esta inscrito al evento " + evento.getTitulo());
        }

        //4. calcular porcentaje de asistencia
        long asistidas = asistenciaClient.getByEstudiante(estudianteId).stream()
                .filter(a -> eventoId.equals(a.getEventoId()))
                .filter(a -> Boolean.TRUE.equals(a.getAsistio()))
                .filter(a -> Integer.valueOf(1).equals(a.getEstatus()))
                .count();
        // TODO: con asistencia por sesiones, el porcentaje real es asistidas / sesiones totales del evento
        // (las sesiones salen de ms-agenda). Por ahora: con al menos una asistencia cuenta como 100%.
        double porcentaje = asistidas > 0 ? 100.0 : 0.0;

        //5. el minimo lo define el organizador para este evento (50% si no ha definido uno)
        double minimo = configuracionService.porcentajeMinimo(eventoId);
        if (porcentaje < minimo) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Asistencia insuficiente: el alumno no alcanza la asistencia requerida en el evento "
                    + evento.getTitulo() + ". Minimo requerido: " + minimo + "%");
        }
        return porcentaje;
    }
}
