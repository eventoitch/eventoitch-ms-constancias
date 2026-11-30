package itch.tpw.service.impl;

import org.springframework.stereotype.Service;

import itch.tpw.client.EventoClient;
import itch.tpw.dto.ConfiguracionConstanciaDto;
import itch.tpw.entity.ConfiguracionConstancia;
import itch.tpw.repository.ConfiguracionConstanciaRepository;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class ConfiguracionConstanciaService {

    //si el organizador no ha definido un porcentaje para el evento, se usa este
    public static final double PORCENTAJE_POR_DEFECTO = 50.0;

    private ConfiguracionConstanciaRepository repository;
    private EventoClient eventoClient;

    //porcentaje que se exige en el evento (el definido por el organizador o el de por defecto)
    public double porcentajeMinimo(Long eventoId) {
        return repository.findByEventoId(eventoId)
                .map(ConfiguracionConstancia::getPorcentajeMinimo)
                .orElse(PORCENTAJE_POR_DEFECTO);
    }

    public ConfiguracionConstanciaDto obtener(Long eventoId) {
        return new ConfiguracionConstanciaDto(eventoId, porcentajeMinimo(eventoId));
    }

    public ConfiguracionConstanciaDto guardar(Long eventoId, Double porcentajeMinimo) {
        //valida que el evento exista (si no, el client lanza 404)
        eventoClient.obtenerEvento(eventoId);

        ConfiguracionConstancia config = repository.findByEventoId(eventoId).orElseGet(() -> {
            ConfiguracionConstancia nueva = new ConfiguracionConstancia();
            nueva.setEventoId(eventoId);
            return nueva;
        });
        config.setPorcentajeMinimo(porcentajeMinimo);
        repository.save(config);
        return new ConfiguracionConstanciaDto(eventoId, porcentajeMinimo);
    }
}
