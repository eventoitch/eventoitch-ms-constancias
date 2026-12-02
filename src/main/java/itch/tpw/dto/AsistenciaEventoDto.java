package itch.tpw.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AsistenciaEventoDto {

    private Long inscripcionId;
    private Long eventoId;
    private String titulo;
    private String ciclo;
    private String estadoEvento;
    private Integer diasAsistidos;
    private Integer diasDelEvento;
    private Double porcentaje;
    private Integer porcentajeMinimo;
    private Boolean cumple;
    private Boolean definitivo;
    private List<DiaAsistenciaDto> dias;
}