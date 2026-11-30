package itch.tpw.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

//porcentaje de asistencia que el organizador exige en cada evento para generar la constancia
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "configuracion_constancia")
public class ConfiguracionConstancia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "evento_id", nullable = false, unique = true)
    private Long eventoId;

    @Column(name = "porcentaje_minimo", nullable = false)
    private Double porcentajeMinimo;
}
