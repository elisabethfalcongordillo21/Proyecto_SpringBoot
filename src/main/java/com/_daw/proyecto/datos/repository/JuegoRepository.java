package com._daw.proyecto.datos.repository;

import com._daw.proyecto.datos.model.Juego;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface JuegoRepository extends JpaRepository<Juego, Long> {
    Optional<Juego> findByIdPandascore(Long idPandascore);
    Optional<Juego> findByIdCheapshark(String idCheapshark);
    Optional<Juego> findFirstByNombreIgnoreCaseAndIdCheapsharkIsNull(String nombre);
}
