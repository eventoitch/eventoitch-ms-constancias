package itch.tpw.dto;

import lombok.*;
import java.time.LocalDateTime;
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class AsistenciaDto {

	
	
	    private Long idAsistencia;
	    private Long inscripcionId;
	    private Long eventoId;
	    private Long estudianteId;
	    private LocalDateTime fechaHoraEntrada;
	    private String metodoValidacion;
	    private Boolean asistio;
	    private Integer estatus;
	
}
