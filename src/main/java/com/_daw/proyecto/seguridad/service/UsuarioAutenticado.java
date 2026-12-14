package com._daw.proyecto.seguridad.service;

import java.util.Map;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.OidcUserInfo;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import com._daw.proyecto.seguridad.model.Usuario;

import lombok.Getter;
import lombok.Setter;

/**
 * Usuario con sesión iniciada (por contraseña, Google o GitHub). En un controlador se obtiene con
 * {@code @AuthenticationPrincipal UsuarioAutenticado actual} y {@code actual.getIdUsuario()}.
 */
public class UsuarioAutenticado extends User implements OidcUser {

    @Getter
    private final Long idUsuario;

    @Getter
    @Setter
    private String nombre;

    private transient OidcIdToken idToken;

    public UsuarioAutenticado(Usuario usuario) {
        super(usuario.getEmail(),
                // Los usuarios de Google/GitHub no tienen contraseña local
                usuario.getContrasena() != null ? usuario.getContrasena() : "",
                usuario.getActivo(),
                true,
                true,
                usuario.getConfirmado(), // sin confirmar = cuenta bloqueada
                usuario.getRoles().stream()
                        .map(rol -> new SimpleGrantedAuthority("ROLE_" + rol.getNombre()))
                        .toList());
        this.idUsuario = usuario.getIdUsuario();
        this.nombre = usuario.getNombre();
    }

    public UsuarioAutenticado conIdToken(OidcIdToken token) {
        this.idToken = token;
        return this;
    }

    @Override
    public String getName() {
        return getUsername();
    }

    @Override
    public Map<String, Object> getAttributes() {
        return Map.of("email", getUsername());
    }

    @Override
    public Map<String, Object> getClaims() {
        return idToken != null ? idToken.getClaims() : getAttributes();
    }

    @Override
    public OidcUserInfo getUserInfo() {
        return null;
    }

    @Override
    public OidcIdToken getIdToken() {
        return idToken;
    }
}
