package com._daw.proyecto.seguridad.service;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

import com._daw.proyecto.seguridad.entity.Usuario;

import lombok.Getter;

/**
 * Usuario con sesión iniciada. En un controlador se obtiene con
 * {@code @AuthenticationPrincipal UsuarioAutenticado actual} y {@code actual.getIdUsuario()}.
 */
@Getter
public class UsuarioAutenticado extends User {

    private final Long idUsuario;
    private final String nombre;

    public UsuarioAutenticado(Usuario usuario) {
        super(usuario.getEmail(),
                // Los usuarios de Google/GitHub no tienen contraseña local
                usuario.getContrasena() != null ? usuario.getContrasena() : "",
                usuario.getActivo(), true, true, true,
                usuario.getRoles().stream()
                        .map(rol -> new SimpleGrantedAuthority("ROLE_" + rol.getNombre()))
                        .toList());
        this.idUsuario = usuario.getIdUsuario();
        this.nombre = usuario.getNombre();
    }
}
