package itch.tpw.client;

import itch.tpw.dto.InscripcionDto;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "inscripciones", path = "/api/inscripciones")
public interface InscripcionFeign {
    @GetMapping("estudiante/{estudianteId}")
    List<InscripcionDto> getByEstudiante(@PathVariable("estudianteId") Long estudianteId);
}