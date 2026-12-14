package com._daw.proyecto.seguridad.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import com._daw.proyecto.seguridad.model.AuditLog;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long>, JpaSpecificationExecutor<AuditLog> {

    @Override
    @EntityGraph(attributePaths = "usuario")
    Page<AuditLog> findAll(Specification<AuditLog> filtro, Pageable pageable);

    Page<AuditLog> findByUsuarioIdUsuario(Long idUsuario, Pageable pageable);

    /** Pares [fechaHora, idUsuario (puede ser null)] para los gráficos. */
    @Query("select a.fechaHora, u.idUsuario from AuditLog a left join a.usuario u where a.fechaHora >= ?1")
    List<Object[]> actividadDesde(LocalDateTime desde);

    @Query("select distinct a.accion from AuditLog a order by a.accion")
    List<String> acciones();

    long countByFechaHoraGreaterThanEqual(LocalDateTime desde);
}
