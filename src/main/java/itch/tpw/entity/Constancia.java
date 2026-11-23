package itch.tpw.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "constancias")
public class Constancia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "estudiante_id", nullable = false)
    private Long estudianteId;

    @Column(name = "evento_id", nullable = false)
    private Long eventoId;

    @Column(name = "folio_unico", nullable = false, unique = true, length = 30)
    private String folioUnico;

    @Column(name = "fecha_emision", nullable = false)
    private LocalDateTime fechaEmision;

    @Column(name = "url_documento_pdf", length = 255)
    private String urlDocumentoPDF;

    @Enumerated(EnumType.STRING)
    @Column(name = "plantilla_usada", nullable = false, length = 20)
    private PlantillaConstancia plantillaUsada;

    //evidencia del porcentaje con que se emitio (se llena cuando conectemos Asistencia)
    @Column(name = "porcentaje_asistencia")
    private Double porcentajeAsistencia;

    @Column(name = "estatus", nullable = false)
    private Integer estatus;
}