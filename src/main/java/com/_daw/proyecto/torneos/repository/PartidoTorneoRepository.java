package com._daw.proyecto.torneos.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com._daw.proyecto.torneos.entity.PartidoTorneo;

public interface PartidoTorneoRepository extends JpaRepository<PartidoTorneo, Long> {

    // Buscar los partidos de un torneo
    Page<PartidoTorneo> findByTorneo_IdTorneo(
        Long idTorneo, Pageable pageable
    );

    // Buscar los partidos ordenados por ronda y posicion
    List<PartidoTorneo> findByTorneo_IdTorneoOrderByRondaAscPosicionAsc(
        Long idTorneo
    );

    // Buscar un partido concreto de una ronda
    Optional<PartidoTorneo> findByTorneo_IdTorneoAndRondaAndPosicion(
        Long idTorneo, int ronda, int posicion
    );

    // Comprobar si un torneo tiene partidos
    boolean existsByTorneo_IdTorneo(Long idTorneo);
}