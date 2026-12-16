package com._daw.proyecto.seguridad.config;

import org.springframework.core.annotation.Order;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com._daw.proyecto.seguridad.model.Rol;
import com._daw.proyecto.seguridad.model.Usuario;
import com._daw.proyecto.seguridad.repository.RolRepository;
import com._daw.proyecto.seguridad.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Carga datos de prueba al arrancar con el perfil "dev":
 * los 3 roles (ADMIN, USUARIO, INVITADO) y un usuario de cada rol,
 * para que el resto del equipo pueda probar sus pantallas.
 */
@Slf4j
@Component
@Profile("dev")
@Order(1)
@RequiredArgsConstructor
public class DevDataLoader implements CommandLineRunner {
    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        Rol admin = crearRol("ADMIN");
        Rol usuario = crearRol("USUARIO");
        Rol invitado = crearRol("INVITADO");

        crearUsuario("Admin", "Principal", "admin@proyecto.com", "1234", admin);
        crearUsuario("Usuario", "De Prueba", "usuario@proyecto.com", "1234", usuario);
        crearUsuario("Invitado", "De Prueba", "invitado@proyecto.com", "1234", invitado);

        log.info("[DEV] Datos de prueba cargados: {} roles, {} usuarios",
                rolRepository.count(), usuarioRepository.count());
    }

    private Rol crearRol(String nombre) {
        return rolRepository.findByNombre(nombre).orElseGet(() -> {
            Rol rol = new Rol();
            rol.setNombre(nombre);
            return rolRepository.save(rol);
        });
    }

    private void crearUsuario(String nombre, String apellidos, String email, String contrasena, Rol... roles) {
        if (usuarioRepository.existsByEmail(email)) {
            return;
        }
        Usuario u = new Usuario();
        u.setNombre(nombre);
        u.setApellidos(apellidos);
        u.setEmail(email);
        u.setContrasena(passwordEncoder.encode(contrasena));
        u.setActivo(true);
        u.setConfirmado(true);
        for (Rol rol : roles) {
            u.getRoles().add(rol);
        }
        usuarioRepository.save(u);
    }
}
