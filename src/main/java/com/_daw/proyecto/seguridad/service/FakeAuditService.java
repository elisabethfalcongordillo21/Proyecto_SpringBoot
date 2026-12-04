package com._daw.proyecto.seguridad.service;

import org.springframework.stereotype.Service;

import com._daw.proyecto.seguridad.entity.Usuario;

import lombok.extern.slf4j.Slf4j;

/**
 * Implementación falsa de AuditService: no guarda nada en la base de datos,
 * solo escribe la acción en el log de la consola.
 * Se sustituirá por una implementación real que use AuditLog.
 */
@Slf4j
@Service
public class FakeAuditService implements AuditService {

    @Override
    public void registrar(Usuario usuario, String accion, String descripcion) {
        String email = (usuario != null) ? usuario.getEmail() : "anónimo";
        log.info("[AUDIT] usuario={} accion={} descripcion={}", email, accion, descripcion);
    }
}
