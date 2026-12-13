package com._daw.proyecto.seguridad.service;

import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com._daw.proyecto.seguridad.model.Rol;
import com._daw.proyecto.seguridad.model.Usuario;
import com._daw.proyecto.seguridad.repository.RolRepository;
import com._daw.proyecto.seguridad.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RegistroService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;
    private final CuentaService cuentaService;

    public boolean existeEmail(String email) {
        return usuarioRepository.existsByEmail(normalizar(email));
    }

    @Transactional
    public Usuario registrar(String nombre, String apellidos, String email, String contrasena) {
        Rol rol = rolRepository.findByNombre("USUARIO")
                .orElseThrow(() -> new IllegalStateException("Falta el rol USUARIO en la base de datos"));

        Usuario usuario = new Usuario();
        usuario.setNombre(nombre.trim());
        usuario.setApellidos(apellidos == null ? null : apellidos.trim());
        usuario.setEmail(normalizar(email));
        usuario.setContrasena(passwordEncoder.encode(contrasena));
        // No podrá entrar hasta pulsar el enlace que se le envía
        usuario.setConfirmado(false);
        usuario.getRoles().add(rol);

        usuarioRepository.save(usuario);
        auditService.registrar(usuario, "REGISTRO", "Alta de cuenta local");
        cuentaService.enviarConfirmacion(usuario);
        return usuario;
    }

    private String normalizar(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
