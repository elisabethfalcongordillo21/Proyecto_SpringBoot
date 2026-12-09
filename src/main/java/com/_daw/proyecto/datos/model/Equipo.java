package com._daw.proyecto.datos.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "equipo")
@Getter
@Setter
@NoArgsConstructor
public class Equipo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_equipo")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_juego", nullable = false)
    private Juego juego;

    @Column(name = "id_api", unique = true)
    private Long idApi;

    @Column(nullable = false)
    private String nombre;

    private String siglas;

    private String imagen;

    private String pais;

    @OneToMany(mappedBy = "equipo", fetch = FetchType.LAZY)
    private List<Jugador> jugadores = new ArrayList<>();

    public void addJugador(Jugador jugador) {
    jugadores.add(jugador);
    jugador.setEquipo(this);
    }
}