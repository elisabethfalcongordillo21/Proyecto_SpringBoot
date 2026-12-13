package com._daw.proyecto.datos.repository;

import com._daw.proyecto.datos.model.Jugador;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface JugadorRepository extends JpaRepository<Jugador, Long> {
    Optional<Jugador> findByIdApi(Long idApi);

    @EntityGraph(attributePaths = "equipo")
    Optional<Jugador> findConEquipoById(Long id);

    Page<Jugador> findByEquipoId(Long equipoId, Pageable pageable);
    List<Jugador> findByEquipoIdOrderByAliasAsc(Long equipoId);
}