package com._daw.proyecto.datos.repository;

import com._daw.proyecto.datos.model.PartidoReal;
import com._daw.proyecto.datos.model.EstadoPartido;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.Optional;

public interface PartidoRealRepository extends JpaRepository<PartidoReal, Long> {
    Optional<PartidoReal> findByIdApi(Long idApi);
    @EntityGraph(attributePaths = {"equipo1", "equipo2", "ganador"})
    Page<PartidoReal> findByEquipo1IdOrEquipo2IdOrderByFechaPartidoDesc(Long id1, Long id2, Pageable pageable);

    @EntityGraph(attributePaths = {"juego", "equipo1", "equipo2", "ganador"})
    @Query("""
        SELECT p FROM PartidoReal p
        WHERE (:juegoId IS NULL OR p.juego.id = :juegoId)
          AND (:estado IS NULL OR p.estado = :estado)
          AND (:texto IS NULL OR LOWER(p.equipo1.nombre) LIKE LOWER(CONCAT('%', :texto, '%'))
               OR LOWER(p.equipo2.nombre) LIKE LOWER(CONCAT('%', :texto, '%')))
          AND (:desde IS NULL OR p.fechaPartido >= :desde)
          AND (:hasta IS NULL OR p.fechaPartido <= :hasta)
        """)
    Page<PartidoReal> buscarAvanzado(Long juegoId, EstadoPartido estado, String texto,
                                     LocalDateTime desde, LocalDateTime hasta, Pageable pageable);
}