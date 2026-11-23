package itch.tpw.dto;

import java.time.LocalDateTime;
import itch.tpw.entity.PlantillaConstancia;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ConstanciaDto {

    private Long id;

    @NotNull(message = "El id del estudiante es obligatorio")
    @Positive(message = "El id del estudiante debe ser positivo")
    private Long estudianteId;

    @NotNull(message = "El id del evento es obligatorio")
    @Positive(message = "El id del evento debe ser positivo")
    private Long eventoId;

    private String folioUnico;
    private LocalDateTime fechaEmision;
    private String urlDocumentoPDF;

    private PlantillaConstancia plantillaUsada;

    private Double porcentajeAsistencia;
    private Integer estatus;
}