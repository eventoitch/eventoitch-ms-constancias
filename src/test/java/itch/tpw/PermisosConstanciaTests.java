package itch.tpw;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ResponseStatusException;

import itch.tpw.client.*;
import itch.tpw.dto.*;
import itch.tpw.entity.Constancia;
import itch.tpw.entity.PlantillaConstancia;
import itch.tpw.repository.ConstanciaRepository;
import itch.tpw.service.impl.ConstanciaServiceImpl;
import itch.tpw.service.impl.PlantillaUsada;

class PermisosConstanciaTests {

	private final ConstanciaRepository repository = mock(ConstanciaRepository.class);
	private final EventoClient eventos = mock(EventoClient.class);
	private final UsuarioClient usuarios = mock(UsuarioClient.class);
	private final ConstanciaServiceImpl service = new ConstanciaServiceImpl(repository, eventos, usuarios,
			mock(InscripcionClient.class), mock(AsistenciaClient.class), new PlantillaUsada());

	private ConstanciaDto peticion(String tipoUsuario) {
		UsuarioDto usuario = new UsuarioDto();
		usuario.setTipoUsuario(tipoUsuario);
		when(usuarios.obtenerUsuario(7L)).thenReturn(usuario);
		ConstanciaDto dto = new ConstanciaDto();
		dto.setEventoId(1L);
		dto.setEstudianteId(7L);
		return dto;
	}

	@Test
	void sinSerStaffNoSeEmitenPlantillasSinAsistencia() {
		for (String tipo : new String[] { "ORGANIZADOR" }) {
			ResponseStatusException error = assertThrows(ResponseStatusException.class,
					() -> service.createConstancia(peticion(tipo), false));
			assertEquals(403, error.getStatusCode().value());
		}
		verifyNoInteractions(repository, eventos);
	}

	@Test
	void elDocenteQuePideLaSuyaDebeCumplirComoParticipante() {
		EventoDto evento = new EventoDto();
		evento.setEstado("FINALIZADO");
		when(eventos.obtenerEvento(1L)).thenReturn(evento);

		ResponseStatusException error = assertThrows(ResponseStatusException.class,
				() -> service.createConstancia(peticion("DOCENTE"), false));
		assertEquals(400, error.getStatusCode().value());
	}

	@Test
	void elStaffSiEmiteLaDePonente() {
		EventoDto evento = new EventoDto();
		evento.setEstado("FINALIZADO");
		when(eventos.obtenerEvento(1L)).thenReturn(evento);
		when(repository.findByEventoIdAndEstudianteId(1L, 7L)).thenReturn(Optional.empty());
		when(repository.save(any())).thenAnswer(i -> i.getArgument(0, Constancia.class));

		assertEquals(PlantillaConstancia.PONENTE,
				service.createConstancia(peticion("DOCENTE"), true).getPlantillaUsada());
	}

	@Test
	void elInvitadoUsaLaPlantillaDeParticipacion() {
		assertEquals(PlantillaConstancia.PARTICIPACION, new PlantillaUsada().tipoPlantilla("INVITADO"));
	}

	@Test
	void laRutaDeAsistenciaNoSeDuplica() throws Exception {
		String ruta = AsistenciaFeign.class.getMethod("obtenerEventosDelEstudiante", Long.class)
				.getAnnotation(GetMapping.class).value()[0];
		assertEquals("/estudiante/{estudianteId}", ruta);
	}
}
