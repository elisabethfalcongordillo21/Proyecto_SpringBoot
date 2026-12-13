package com._daw.proyecto.seguridad.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com._daw.proyecto.seguridad.model.AuditLog;
import com._daw.proyecto.seguridad.model.Usuario;
import com._daw.proyecto.seguridad.repository.AuditLogRepository;

import lombok.RequiredArgsConstructor;

/** Guarda cada acción en la tabla audit_log. */
@Service
@RequiredArgsConstructor
public class AuditServiceImpl implements AuditService {

    private final AuditLogRepository auditLogRepository;

    @Override
    @Transactional
    public void registrar(Usuario usuario, String accion, String descripcion) {
        AuditLog log = new AuditLog();
        log.setUsuario(usuario);
        log.setAccion(recortar(accion, 100));
        log.setDescripcion(recortar(descripcion, 1000));
        auditLogRepository.save(log);
    }

    private String recortar(String texto, int maximo) {
        return texto == null || texto.length() <= maximo ? texto : texto.substring(0, maximo);
    }
}
