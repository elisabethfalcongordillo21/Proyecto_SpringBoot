package com._daw.proyecto.datos.repository;

import com._daw.proyecto.datos.model.Equipo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import com._daw.proyecto.datos.dto.EquiposPorJuegoDTO;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface EquipoRepository extends JpaRepository<Equipo, Long> {
    Optional<Equipo> findByIdApi(Long idApi);
    Page<Equipo> findByJuegoId(Long juegoId, Pageable pageable);
    @EntityGraph(attributePaths = "juego")
    Page<Equipo> findByNombreContainingIgnoreCase(String texto, Pageable pageable);

    @Query("SELECT new com._daw.proyecto.datos.dto.EquiposPorJuegoDTO(j.nombre, COUNT(e)) "
         + "FROM Equipo e JOIN e.juego j GROUP BY j.id, j.nombre ORDER BY COUNT(e) DESC")
    List<EquiposPorJuegoDTO> contarPorJuego();
}
