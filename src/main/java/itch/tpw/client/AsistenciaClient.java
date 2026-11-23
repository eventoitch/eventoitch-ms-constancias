package itch.tpw.client;

import itch.tpw.dto.AsistenciaDto;
import lombok.AllArgsConstructor;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;
import feign.FeignException;
import java.util.ArrayList;
import java.util.List;

@Component
@AllArgsConstructor
public class AsistenciaClient {

    private AsistenciaFeign asistenciaFeign;

    public List<AsistenciaDto> getByEstudiante(Long estudianteId) {
        try {
            return asistenciaFeign.getByEstudiante(estudianteId);
        } catch (FeignException.NotFound e) {
            return new ArrayList<>();
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "El servicio de asistencia no esta disponible");
        }
    }
}