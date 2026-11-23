package itch.tpw.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import itch.tpw.dto.ConstanciaDto;
import itch.tpw.service.ConstanciaService;
import itch.tpw.service.impl.ConstanciaPDFService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@CrossOrigin("*")
@RestController
@AllArgsConstructor
@RequestMapping("/api/constancias")
public class ConstanciaController {

    private ConstanciaService constanciaService;
    private ConstanciaPDFService constanciaPDFService;

    //construir el REST API para generar una constancia
    @PostMapping
    public ResponseEntity<ConstanciaDto> createConstancia(@Valid @RequestBody ConstanciaDto constanciaDto) {
        return new ResponseEntity<>(constanciaService.createConstancia(constanciaDto), HttpStatus.CREATED);
    }

    //construir el REST API para obtener una constancia por id
    @GetMapping("{id}")
    public ResponseEntity<ConstanciaDto> getConstanciaById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(constanciaService.getConstanciaById(id));
    }

    //construir el REST API para listar las constancias vigentes
    @GetMapping
    public ResponseEntity<List<ConstanciaDto>> getAllConstancias() {
        return ResponseEntity.ok(constanciaService.getAllConstancias());
    }

    //construir el REST API para verificar una constancia por folio
    @GetMapping("folio/{folio}")
    public ResponseEntity<ConstanciaDto> getConstanciaByFolio(@PathVariable("folio") String folio) {
        return ResponseEntity.ok(constanciaService.getConstanciaByFolio(folio));
    }

    //construir el REST API para listar las constancias de un estudiante
    @GetMapping("estudiante/{estudianteId}")
    public ResponseEntity<List<ConstanciaDto>> getConstanciasByEstudiante(@PathVariable("estudianteId") Long estudianteId) {
        return ResponseEntity.ok(constanciaService.getConstanciasByEstudiante(estudianteId));
    }

    //construir el REST API para listar las constancias de un evento
    @GetMapping("evento/{eventoId}")
    public ResponseEntity<List<ConstanciaDto>> getConstanciasByEvento(@PathVariable("eventoId") Long eventoId) {
        return ResponseEntity.ok(constanciaService.getConstanciasByEvento(eventoId));
    }

    //construir el REST API para revocar una constancia (borrado logico)
    @DeleteMapping("{id}")
    public ResponseEntity<String> deleteConstancia(@PathVariable("id") Long id) {
        constanciaService.deleteConstancia(id);
        return ResponseEntity.ok("Constancia revocada correctamente con el ID: " + id);
    }
  //construir el REST API para descargar el pdf de una constancia por id
    @GetMapping("{id}/pdf")
    public ResponseEntity<byte[]> descargarPdf(@PathVariable("id") Long id) {
        byte[] pdf = constanciaPDFService.generarPdfPorId(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=constancia-" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    //construir el REST API para descargar el pdf de una constancia por folio
    @GetMapping("folio/{folio}/pdf")
    public ResponseEntity<byte[]> descargarPdfPorFolio(@PathVariable("folio") String folio) {
        byte[] pdf = constanciaPDFService.generarPdfPorFolio(folio);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=constancia-" + folio + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}