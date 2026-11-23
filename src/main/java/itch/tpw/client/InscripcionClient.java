package itch.tpw.client;

import feign.FeignException;
import itch.tpw.dto.InscripcionDto;
import lombok.AllArgsConstructor;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;


@Component
@AllArgsConstructor
public class InscripcionClient {

    private InscripcionFeign inscripcionFeign;

    public List<InscripcionDto> getByEstudiante(Long estudianteId) {
        try {
            return inscripcionFeign.getByEstudiante(estudianteId);
        } catch (FeignException.NotFound e) {
            return new ArrayList<>();
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "El servicio de inscripciones no esta disponible");
        }
    }
}