package com._daw.proyecto.torneos.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

import com._daw.proyecto.torneos.enums.EstadoPartido;

@Entity
@Table(
    name = "partidos_torneo",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {"id_torneo", "ronda", "posicion"}
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PartidoTorneo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPartidoTorneo;

    @Column(nullable = false)
    private int ronda;

    @Column(nullable = false)
    private int posicion;

    private Integer puntuacion1;

    private Integer puntuacion2;

    private LocalDateTime fechaPartido;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoPartido estado = EstadoPartido.PENDIENTE;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_torneo", nullable = false)
    private Torneo torneo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_participante1")
    private Inscripcion participante1;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_participante2")
    private Inscripcion participante2;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_ganador")
    private Inscripcion ganador;
}