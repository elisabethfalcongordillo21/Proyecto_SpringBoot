package com._daw.proyecto.datos.repository;

import com._daw.proyecto.datos.model.Oferta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface OfertaRepository extends JpaRepository<Oferta, Long> {
    Optional<Oferta> findByIdApi(String idApi);
}