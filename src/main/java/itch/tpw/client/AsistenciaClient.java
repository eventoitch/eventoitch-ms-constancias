package itch.tpw.client;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import feign.FeignException;
import itch.tpw.dto.AsistenciaEventoDto;
import lombok.AllArgsConstructor;

@Component
@AllArgsConstructor
public class AsistenciaClient {

    private AsistenciaFeign asistenciaFeign;

    //avance del estudiante en un evento, tal como lo calcula ms-asistencia
    public AsistenciaEventoDto obtenerAvance(Long estudianteId, Long eventoId) {
        try {
            return asistenciaFeign.obtenerEventosDelEstudiante(estudianteId).stream()
                    .filter(e -> eventoId.equals(e.getEventoId()))
                    .findFirst()
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,
                            "El estudiante " + estudianteId + " no esta inscrito en el evento " + eventoId));
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Asistencia no encontro al estudiante " + estudianteId);
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "El servicio de asistencia no esta disponible");
        }
    }
}