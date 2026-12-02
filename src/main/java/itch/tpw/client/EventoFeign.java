package itch.tpw.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import itch.tpw.dto.EventoDto;

//name = nombre del servicio en Eureka
@FeignClient(name = "ms-eventos", contextId = "eventoFeign", path = "/api/evento")
public interface EventoFeign {

    @GetMapping("/{id}")
    EventoDto obtenerEvento(@PathVariable("id") Long id);

    @GetMapping("/buscar")
    List<EventoDto> buscarPorTitulo(@RequestParam("titulo") String titulo);

    @GetMapping("/buscar")
    List<EventoDto> listar();
}