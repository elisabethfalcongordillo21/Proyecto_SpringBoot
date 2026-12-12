package com._daw.proyecto.datos.repository;

import com._daw.proyecto.datos.model.Oferta;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface OfertaRepository extends JpaRepository<Oferta, Long> {

    Optional<Oferta> findByIdApi(String idApi);

    @EntityGraph(attributePaths = "juego")
    @Query("""
        SELECT o FROM Oferta o
        WHERE (:texto IS NULL OR LOWER(o.juego.nombre) LIKE LOWER(CONCAT('%', :texto, '%')))
          AND (:tienda IS NULL OR o.tienda = :tienda)
          AND (:precioMax IS NULL OR o.precioOferta <= :precioMax)
          AND (:descuentoMin IS NULL OR o.descuento >= :descuentoMin)
        """)
    Page<Oferta> buscarAvanzado(String texto, String tienda, BigDecimal precioMax,
                                BigDecimal descuentoMin, Pageable pageable);

    @Query("SELECT DISTINCT o.tienda FROM Oferta o WHERE o.tienda IS NOT NULL ORDER BY o.tienda")
    List<String> listarTiendas();
}