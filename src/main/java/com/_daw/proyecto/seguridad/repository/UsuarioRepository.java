package com._daw.proyecto.seguridad.repository;

import java.util.Optional;
import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com._daw.proyecto.seguridad.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    /** Igual que findByEmail pero cargando también los roles (para el login). */
    @EntityGraph(attributePaths = "roles")
    Optional<Usuario> findWithRolesByEmail(String email);

    boolean existsByEmail(String email);

    // Obtener usuarios activos y confirmados
    List<Usuario> findByActivoTrueAndConfirmadoTrue();
}