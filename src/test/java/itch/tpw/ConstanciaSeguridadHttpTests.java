package itch.tpw;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

import itch.tpw.client.AsistenciaClient;
import itch.tpw.client.EventoClient;
import itch.tpw.client.InscripcionClient;
import itch.tpw.client.UsuarioClient;
import itch.tpw.controller.ConstanciaController;
import itch.tpw.dto.UsuarioDto;
import itch.tpw.exception.GlobalExceptionHandler;
import itch.tpw.repository.ConstanciaRepository;
import itch.tpw.security.ManejadorErroresSeguridad;
import itch.tpw.security.SecurityConfig;
import itch.tpw.service.impl.ConstanciaPDFService;
import itch.tpw.service.impl.ConstanciaServiceImpl;
import itch.tpw.service.impl.PlantillaUsada;

@WebMvcTest(controllers = ConstanciaController.class)
@Import({ SecurityConfig.class, ManejadorErroresSeguridad.class, GlobalExceptionHandler.class,
		ConstanciaServiceImpl.class, PlantillaUsada.class })
@TestPropertySource(properties = "seguridad.jwt.secreto=" + ConstanciaSeguridadHttpTests.SECRETO)
@EnableWebSecurity
class ConstanciaSeguridadHttpTests {

	static final String SECRETO = "secreto-de-pruebas-con-al-menos-treinta-y-dos-caracteres";
	private static final String PETICION = "{\"eventoId\":1,\"estudianteId\":7}";

	@Autowired
	private MockMvc mvc;
	@MockitoBean
	private ConstanciaRepository repository;
	@MockitoBean
	private EventoClient eventos;
	@MockitoBean
	private UsuarioClient usuarios;
	@MockitoBean
	private InscripcionClient inscripciones;
	@MockitoBean
	private AsistenciaClient asistencia;
	@MockitoBean
	private ConstanciaPDFService pdf;

	@Test
	void sinTokenEs401() throws Exception {
		mvc.perform(post("/api/constancias").contentType(MediaType.APPLICATION_JSON).content(PETICION))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void unDocenteSoloPuedeAspirarALaDeParticipacion() throws Exception {
		UsuarioDto docente = new UsuarioDto();
		docente.setTipoUsuario("DOCENTE");
		when(usuarios.obtenerUsuario(7L)).thenReturn(docente);
		when(eventos.obtenerEvento(1L)).thenReturn(new itch.tpw.dto.EventoDto());
		SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), new JWTClaimsSet.Builder()
				.claim("tipo", "ACCESS").claim("rol", "DOCENTE").claim("usuarioId", 7)
				.expirationTime(Date.from(Instant.now().plusSeconds(300))).build());
		jwt.sign(new MACSigner(SECRETO.getBytes(StandardCharsets.UTF_8)));

		mvc.perform(post("/api/constancias").header("Authorization", "Bearer " + jwt.serialize())
				.contentType(MediaType.APPLICATION_JSON).content(PETICION))
				.andExpect(status().isBadRequest());
	}
}
