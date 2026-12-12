package com._daw.proyecto.torneos.repository;

import java.util.List;
import java.time.LocalDate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com._daw.proyecto.torneos.entity.Torneo;
import com._daw.proyecto.torneos.enums.EstadoTorneo;

public interface TorneoRepository extends JpaRepository<Torneo, Long> {

    // Buscar torneos por nombre
    Page<Torneo> findByNombreContainingIgnoreCase(String nombre, Pageable pageable);

    // Buscar torneos por estado
    Page<Torneo> findByEstado(EstadoTorneo estado, Pageable pageable);

    // Contar torneos por estado
    long countByEstado(EstadoTorneo estado);

    // Obtener torneos por estado sin paginacion
    @EntityGraph(attributePaths = "juego")
    List<Torneo> findByEstado(EstadoTorneo estado);

    // Obtener todos los torneos para el PDF
    @EntityGraph(attributePaths = "juego")
    List<Torneo> findAll();

    // Filtrar por videojuego
    @EntityGraph(attributePaths = "juego")
    List<Torneo> findByJuego_Id(Long idJuego);

    // Filtrar por fecha de inicio
    @EntityGraph(attributePaths = "juego")
    List<Torneo> findByFechaInicioBetween(LocalDate desde, LocalDate hasta);

    // Filtrar por videojuego y fechas
    @EntityGraph(attributePaths = "juego")
    List<Torneo> findByJuego_IdAndFechaInicioBetween(
        Long idJuego, LocalDate desde, LocalDate hasta
    );
}