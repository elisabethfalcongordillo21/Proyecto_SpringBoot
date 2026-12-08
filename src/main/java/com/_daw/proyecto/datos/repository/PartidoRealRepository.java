package com._daw.proyecto.datos.repository;

import com._daw.proyecto.datos.model.PartidoReal;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PartidoRealRepository extends JpaRepository<PartidoReal, Long> {
    Optional<PartidoReal> findByIdApi(Long idApi);
}