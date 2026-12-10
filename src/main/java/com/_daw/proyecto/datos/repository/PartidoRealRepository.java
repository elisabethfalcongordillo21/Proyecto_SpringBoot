package com._daw.proyecto.datos.repository;

import com._daw.proyecto.datos.model.PartidoReal;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PartidoRealRepository extends JpaRepository<PartidoReal, Long> {
    Optional<PartidoReal> findByIdApi(Long idApi);
    @EntityGraph(attributePaths = {"equipo1", "equipo2", "ganador"})
    Page<PartidoReal> findByEquipo1IdOrEquipo2IdOrderByFechaPartidoDesc(Long id1, Long id2, Pageable pageable);
}