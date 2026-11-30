package itch.tpw.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import itch.tpw.dto.ConfiguracionConstanciaDto;
import itch.tpw.service.impl.ConfiguracionConstanciaService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

/*
 * Pizarrón (organizador): determina el % de asistencia que debe tener un participante
 * para que se genere la constancia. Cualquier usuario autenticado puede consultarlo.
 */
@CrossOrigin("*")
@RestController
@AllArgsConstructor
@RequestMapping("/api/constancias/configuracion")
public class ConfiguracionConstanciaController {

    private ConfiguracionConstanciaService configuracionService;

    //consultar el porcentaje minimo de un evento
    @GetMapping("evento/{eventoId}")
    public ResponseEntity<ConfiguracionConstanciaDto> obtener(@PathVariable("eventoId") Long eventoId) {
        return ResponseEntity.ok(configuracionService.obtener(eventoId));
    }

    //definir o cambiar el porcentaje minimo de un evento
    @PutMapping("evento/{eventoId}")
    @PreAuthorize("hasAnyRole('ORGANIZADOR','ADMINISTRADOR')")
    public ResponseEntity<ConfiguracionConstanciaDto> guardar(@PathVariable("eventoId") Long eventoId,
                                                              @Valid @RequestBody ConfiguracionConstanciaDto dto) {
        return ResponseEntity.ok(configuracionService.guardar(eventoId, dto.getPorcentajeMinimo()));
    }
}
