package com._daw.proyecto.datos.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "juego")
@Getter
@Setter
@NoArgsConstructor
public class Juego {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_juego")
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(length = 2000)
    private String descripcion;

    private String imagen;

    @Column(name = "id_pandascore", unique = true)
    private Long idPandascore;

    @Column(name = "id_cheapshark", unique = true)
    private String idCheapshark;
}