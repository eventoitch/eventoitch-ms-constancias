package itch.tpw.client;

import itch.tpw.dto.AsistenciaDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.List;

@FeignClient(name = "ms-asistencia", contextId = "asistenciaFeign", path = "/api/asistencia")
public interface AsistenciaFeign {
    @GetMapping("estudiante/{estudianteId}")
    List<AsistenciaDto> getByEstudiante(@PathVariable("estudianteId") Long estudianteId);
}