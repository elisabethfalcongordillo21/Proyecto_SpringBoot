package com._daw.proyecto.datos.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "oferta")
@Getter
@Setter
@NoArgsConstructor
public class Oferta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_oferta")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_juego", nullable = false)
    private Juego juego;

    // dealID de CheapShark (es texto, no número)
    @Column(name = "id_api", unique = true)
    private String idApi;

    private String tienda;

    @Column(name = "precio_original", precision = 10, scale = 2)
    private BigDecimal precioOriginal;

    @Column(name = "precio_oferta", precision = 10, scale = 2)
    private BigDecimal precioOferta;

    // porcentaje de descuento, por ejemplo 75.00
    @Column(precision = 5, scale = 2)
    private BigDecimal descuento;

    @Column(length = 500)
    private String url;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;
}