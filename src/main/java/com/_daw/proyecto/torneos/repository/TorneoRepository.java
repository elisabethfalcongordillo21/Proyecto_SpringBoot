package com._daw.proyecto.torneos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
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
}