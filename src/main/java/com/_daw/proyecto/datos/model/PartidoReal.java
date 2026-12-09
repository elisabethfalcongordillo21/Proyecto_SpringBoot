package com._daw.proyecto.datos.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "partido_real")
@Getter
@Setter
@NoArgsConstructor
public class PartidoReal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_partido_real")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_juego", nullable = false)
    private Juego juego;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_equipo1")
    private Equipo equipo1;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_equipo2")
    private Equipo equipo2;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_ganador")
    private Equipo ganador;

    @Column(name = "id_api", unique = true)
    private Long idApi;

    @Column(name = "fecha_partido")
    private LocalDateTime fechaPartido;

    private Integer puntuacion1;

    private Integer puntuacion2;

    // not_started, running, finished, canceled...
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoPartido estado = EstadoPartido.NO_INICIADO;
}