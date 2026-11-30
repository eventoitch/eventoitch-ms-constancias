package itch.tpw.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ConfiguracionConstanciaDto {

    private Long eventoId;

    @NotNull(message = "El porcentaje minimo es obligatorio")
    @DecimalMin(value = "1.0", message = "El porcentaje minimo debe estar entre 1 y 100")
    @DecimalMax(value = "100.0", message = "El porcentaje minimo debe estar entre 1 y 100")
    private Double porcentajeMinimo;
}
