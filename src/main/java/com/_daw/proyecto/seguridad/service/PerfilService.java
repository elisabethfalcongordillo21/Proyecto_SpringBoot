package com._daw.proyecto.seguridad.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com._daw.proyecto.seguridad.model.AuditLog;
import com._daw.proyecto.seguridad.model.Usuario;
import com._daw.proyecto.seguridad.repository.AuditLogRepository;
import com._daw.proyecto.seguridad.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PerfilService {

    private final UsuarioRepository usuarioRepository;
    private final AuditLogRepository auditLogRepository;
    private final AuditService auditService;

    public Usuario usuario(Long id) {
        return usuarioRepository.findById(id).orElseThrow();
    }

    public Page<AuditLog> actividad(Long id, Pageable pagina) {
        return auditLogRepository.findByUsuarioIdUsuario(id, pagina);
    }

    /** @param foto nombre del fichero nuevo, o null para conservar la actual */
    @Transactional
    public void actualizar(Long id, String nombre, String apellidos, String foto) {
        Usuario usuario = usuario(id);
        usuario.setNombre(nombre.trim());
        usuario.setApellidos(apellidos == null ? null : apellidos.trim());
        if (foto != null) {
            usuario.setFoto(foto);
        }
        auditService.registrar(usuario, "EDITAR_PERFIL", "Modificación de los datos personales");
    }
}
