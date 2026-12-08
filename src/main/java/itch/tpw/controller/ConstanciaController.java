package itch.tpw.controller;

import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import itch.tpw.dto.ConstanciaDto;
import itch.tpw.security.JwtUtils;
import itch.tpw.service.ConstanciaService;
import itch.tpw.service.impl.ConstanciaPDFService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

/*
 * Permisos (pizarrón):
 * - Estudiante, docente e invitado: piden y descargan SOLO sus constancias (el id sale del token);
 *   la constancia solo se genera si cumple el % de asistencia del evento.
 * - Organizador y administrador: ven todas, generan para cualquiera y revocan.
 */
@CrossOrigin("*")
@RestController
@AllArgsConstructor
@RequestMapping("/api/constancias")
public class ConstanciaController {

    private ConstanciaService constanciaService;
    private ConstanciaPDFService constanciaPDFService;

    //construir el REST API para generar una constancia
    @PostMapping
    public ResponseEntity<ConstanciaDto> createConstancia(@Valid @RequestBody ConstanciaDto constanciaDto,
                                                          @AuthenticationPrincipal Jwt jwt) {
        // quien no es staff solo puede pedir la suya: se ignora el id que mande el cliente
        if (!JwtUtils.esStaff(jwt)) {
            constanciaDto.setEstudianteId(JwtUtils.usuarioId(jwt));
        }
        return new ResponseEntity<>(constanciaService.createConstancia(constanciaDto, JwtUtils.esStaff(jwt)),
                HttpStatus.CREATED);
    }

    //construir el REST API para obtener una constancia por id
    @GetMapping("{id}")
    public ResponseEntity<ConstanciaDto> getConstanciaById(@PathVariable("id") Long id,
                                                           @AuthenticationPrincipal Jwt jwt) {
        ConstanciaDto constancia = constanciaService.getConstanciaById(id);
        JwtUtils.exigirPropietario(jwt, constancia.getEstudianteId());
        return ResponseEntity.ok(constancia);
    }

    //construir el REST API para listar las constancias vigentes
    @GetMapping
    @PreAuthorize("hasAnyRole('ORGANIZADOR','ADMINISTRADOR')")
    public ResponseEntity<List<ConstanciaDto>> getAllConstancias() {
        return ResponseEntity.ok(constanciaService.getAllConstancias());
    }

    //construir el REST API para verificar una constancia por folio
    @GetMapping("folio/{folio}")
    public ResponseEntity<ConstanciaDto> getConstanciaByFolio(@PathVariable("folio") String folio,
                                                              @AuthenticationPrincipal Jwt jwt) {
        ConstanciaDto constancia = constanciaService.getConstanciaByFolio(folio);
        JwtUtils.exigirPropietario(jwt, constancia.getEstudianteId());
        return ResponseEntity.ok(constancia);
    }

    //construir el REST API para listar las constancias de un estudiante
    @GetMapping("estudiante/{estudianteId}")
    public ResponseEntity<List<ConstanciaDto>> getConstanciasByEstudiante(@PathVariable("estudianteId") Long estudianteId,
                                                                          @AuthenticationPrincipal Jwt jwt) {
        JwtUtils.exigirPropietario(jwt, estudianteId);
        return ResponseEntity.ok(constanciaService.getConstanciasByEstudiante(estudianteId));
    }

    //construir el REST API para listar las constancias de un evento
    @GetMapping("evento/{eventoId}")
    @PreAuthorize("hasAnyRole('ORGANIZADOR','ADMINISTRADOR')")
    public ResponseEntity<List<ConstanciaDto>> getConstanciasByEvento(@PathVariable("eventoId") Long eventoId) {
        return ResponseEntity.ok(constanciaService.getConstanciasByEvento(eventoId));
    }

    //construir el REST API para revocar una constancia (borrado logico)
    @DeleteMapping("{id}")
    @PreAuthorize("hasAnyRole('ORGANIZADOR','ADMINISTRADOR')")
    public ResponseEntity<String> deleteConstancia(@PathVariable("id") Long id) {
        constanciaService.deleteConstancia(id);
        return ResponseEntity.ok("Constancia revocada correctamente con el ID: " + id);
    }

    //construir el REST API para descargar el pdf de una constancia por id
    @GetMapping("{id}/pdf")
    public ResponseEntity<byte[]> descargarPdf(@PathVariable("id") Long id,
                                               @AuthenticationPrincipal Jwt jwt) {
        JwtUtils.exigirPropietario(jwt, constanciaService.getConstanciaById(id).getEstudianteId());
        byte[] pdf = constanciaPDFService.generarPdfPorId(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=constancia-" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    //construir el REST API para descargar el pdf de una constancia por folio
    @GetMapping("folio/{folio}/pdf")
    public ResponseEntity<byte[]> descargarPdfPorFolio(@PathVariable("folio") String folio,
                                                       @AuthenticationPrincipal Jwt jwt) {
        JwtUtils.exigirPropietario(jwt, constanciaService.getConstanciaByFolio(folio).getEstudianteId());
        byte[] pdf = constanciaPDFService.generarPdfPorFolio(folio);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=constancia-" + folio + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
