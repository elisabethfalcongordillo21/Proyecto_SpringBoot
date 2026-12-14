package com._daw.proyecto.seguridad.repository;

import java.util.Optional;
import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com._daw.proyecto.seguridad.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    /** Igual que findByEmail pero cargando también los roles (para el login). */
    @EntityGraph(attributePaths = "roles")
    Optional<Usuario> findWithRolesByEmail(String email);

    boolean existsByEmail(String email);

    Optional<Usuario> findByProveedorAndIdProveedor(
        String proveedor, String idProveedor
    );

    /** Listado del panel: texto en nombre, apellidos o email, y estado opcional. */
    @Query("""
            select u from Usuario u
            where (lower(u.nombre) like lower(concat('%', :texto, '%'))
                or lower(coalesce(u.apellidos, '')) like lower(concat('%', :texto, '%'))
                or lower(u.email) like lower(concat('%', :texto, '%')))
              and (:activo is null or u.activo = :activo)
            """)
    Page<Usuario> buscar(String texto, Boolean activo, Pageable pageable);

    long countByActivo(Boolean activo);

    long countByConfirmado(Boolean confirmado);

    // Obtener usuarios activos y confirmados
    List<Usuario> findByActivoTrueAndConfirmadoTrue();
}