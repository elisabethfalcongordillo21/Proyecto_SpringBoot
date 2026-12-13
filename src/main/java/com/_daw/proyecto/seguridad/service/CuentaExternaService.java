package com._daw.proyecto.seguridad.service;

import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com._daw.proyecto.seguridad.model.Rol;
import com._daw.proyecto.seguridad.model.Usuario;
import com._daw.proyecto.seguridad.repository.RolRepository;
import com._daw.proyecto.seguridad.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;

/** Busca, enlaza o crea el usuario que entra con Google o GitHub. */
@Service
@RequiredArgsConstructor
public class CuentaExternaService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final AuditService auditService;

    /** @param email dirección ya verificada por el proveedor */
    @Transactional
    public UsuarioAutenticado acceder(String proveedor, String idProveedor, String email, String nombre) {
        String correo = email.trim().toLowerCase(Locale.ROOT);
        Usuario usuario = usuarioRepository.findByProveedorAndIdProveedor(proveedor, idProveedor)
                .or(() -> usuarioRepository.findByEmail(correo))
                .orElse(null);

        if (usuario == null) {
            usuario = new Usuario();
            usuario.setEmail(correo);
            usuario.setNombre(recortar(nombre == null || nombre.isBlank() ? correo : nombre, 100));
            usuario.setConfirmado(true);
            Rol rol = rolRepository.findByNombre("USUARIO")
                    .orElseThrow(() -> new IllegalStateException("Falta el rol USUARIO en la base de datos"));
            usuario.getRoles().add(rol);
            usuario.setProveedor(proveedor);
            usuario.setIdProveedor(idProveedor);
            usuarioRepository.save(usuario);
            auditService.registrar(usuario, "REGISTRO", "Alta con " + proveedor);
        } else {
            if (!usuario.getConfirmado()) {
                // Alguien registró este email sin demostrar que era suyo: se anula su contraseña
                usuario.setContrasena(null);
                usuario.setConfirmado(true);
            }
            if (usuario.getProveedor() == null) {
                usuario.setProveedor(proveedor);
                usuario.setIdProveedor(idProveedor);
            }
        }
        return new UsuarioAutenticado(usuario);
    }

    private String recortar(String texto, int maximo) {
        return texto.length() <= maximo ? texto : texto.substring(0, maximo);
    }
}
