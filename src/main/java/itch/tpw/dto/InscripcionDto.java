package itch.tpw.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor

public class InscripcionDto {
	
	
	    private Long id;
	    private Long eventoId;
	    private Long estudianteId;
	    private LocalDateTime fechaInscripcion;
	    private String estado;
	

}
