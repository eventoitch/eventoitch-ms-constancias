package itch.tpw.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DiaAsistenciaDto {

    private LocalDate fecha;
    //PRESENTE, FALTA o PENDIENTE (en asistencia es un enum, aqui basta un String)
    private String situacion;
}