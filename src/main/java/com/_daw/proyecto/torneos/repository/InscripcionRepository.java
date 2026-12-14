package com._daw.proyecto.torneos.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com._daw.proyecto.torneos.entity.Inscripcion;
import com._daw.proyecto.torneos.enums.EstadoInscripcion;

public interface InscripcionRepository extends JpaRepository<Inscripcion, Long> {

    // Buscar las inscripciones de un torneo
    Page<Inscripcion> findByTorneo_IdTorneo(Long idTorneo, Pageable pageable);

    // Buscar las inscripciones de un torneo por estado
    List<Inscripcion> findByTorneo_IdTorneoAndEstado(
        Long idTorneo, EstadoInscripcion estado
    );

    // Comprobar si un usuario esta inscrito en un torneo
    Optional<Inscripcion> findByTorneo_IdTorneoAndUsuario_IdUsuario(
        Long idTorneo, Long idUsuario
    );

    // Contar las inscripciones de un torneo por estado
    long countByTorneo_IdTorneoAndEstado(
        Long idTorneo, EstadoInscripcion estado
    );
}