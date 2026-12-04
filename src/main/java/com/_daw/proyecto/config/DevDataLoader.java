package com._daw.proyecto.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com._daw.proyecto.model.Rol;
import com._daw.proyecto.model.Usuario;
import com._daw.proyecto.repository.RolRepository;
import com._daw.proyecto.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Carga datos de prueba al arrancar con el perfil "dev":
 * los roles ADMIN y USUARIO, y 3 usuarios.
 */
@Slf4j
@Component
@Profile("dev")
@RequiredArgsConstructor
public class DevDataLoader implements CommandLineRunner {

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;

    @Override
    @Transactional
    public void run(String... args) {
        Rol admin = crearRol("ADMIN");
        Rol usuario = crearRol("USUARIO");

        // TODO: cifrar la contraseña cuando se añada Spring Security (PasswordEncoder)
        crearUsuario("Admin", "Principal", "admin@proyecto.com", "1234", admin, usuario);
        crearUsuario("Ana", "García López", "ana@proyecto.com", "1234", usuario);
        crearUsuario("Luis", "Martín Pérez", "luis@proyecto.com", "1234", usuario);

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
        u.setContrasena(contrasena);
        u.setActivo(true);
        u.setConfirmado(true);
        for (Rol rol : roles) {
            u.getRoles().add(rol);
        }
        usuarioRepository.save(u);
    }
}
