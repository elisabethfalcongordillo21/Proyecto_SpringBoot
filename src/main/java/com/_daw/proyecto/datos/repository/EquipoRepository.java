package com._daw.proyecto.datos.repository;

import com._daw.proyecto.datos.model.Equipo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EquipoRepository extends JpaRepository<Equipo, Long> {
    Optional<Equipo> findByIdApi(Long idApi);
    Page<Equipo> findByJuegoId(Long juegoId, Pageable pageable);
    @EntityGraph(attributePaths = "juego")
    Page<Equipo> findByNombreContainingIgnoreCase(String texto, Pageable pageable);
}