package com._daw.proyecto.datos.repository;

import com._daw.proyecto.datos.model.Wishlist;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WishlistRepository extends JpaRepository<Wishlist, Long> {
    Page<Wishlist> findByUsuarioIdUsuario(Long idUsuario, Pageable pageable);
    Optional<Wishlist> findByUsuarioIdUsuarioAndJuegoId(Long idUsuario, Long juegoId);
    List<Wishlist> findByJuegoIdAndNotificarOfertasTrue(Long juegoId);
}