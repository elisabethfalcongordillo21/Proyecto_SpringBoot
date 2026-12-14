package com._daw.proyecto.seguridad.service;

import java.util.List;
import java.util.Map;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import lombok.RequiredArgsConstructor;

/** Lee los datos de Google (OpenID) y GitHub (OAuth2) y los convierte en un usuario propio. */
@Service
@RequiredArgsConstructor
public class OAuthUsuarioService {

    private final CuentaExternaService cuentaExternaService;

    public OidcUser google(OidcUserRequest peticion) {
        OidcUser datos = new OidcUserService().loadUser(peticion);
        if (!Boolean.TRUE.equals(datos.getEmailVerified())) {
            throw error("email_no_verificado");
        }
        return comprobar(cuentaExternaService.acceder(
                "google", datos.getSubject(), datos.getEmail(), datos.getFullName()))
                .conIdToken(datos.getIdToken());
    }

    public OAuth2User github(OAuth2UserRequest peticion) {
        OAuth2User datos = new DefaultOAuth2UserService().loadUser(peticion);
        String nombre = datos.getAttribute("name") != null
                ? datos.getAttribute("name")
                : datos.getAttribute("login");
        return comprobar(cuentaExternaService.acceder(
                "github", String.valueOf((Object) datos.getAttribute("id")),
                emailGithub(peticion.getAccessToken().getTokenValue()), nombre));
    }

    // El email del perfil de GitHub puede venir vacío o sin verificar: se pide la lista
    private String emailGithub(String token) {
        List<Map<String, Object>> emails = RestClient.create().get()
                .uri("https://api.github.com/user/emails")
                .header("Authorization", "Bearer " + token)
                .retrieve()
                .body(new ParameterizedTypeReference<>() { });
        return emails.stream()
                .filter(e -> Boolean.TRUE.equals(e.get("primary")) && Boolean.TRUE.equals(e.get("verified")))
                .map(e -> (String) e.get("email"))
                .findFirst()
                .orElseThrow(() -> error("email_no_verificado"));
    }

    private UsuarioAutenticado comprobar(UsuarioAutenticado usuario) {
        if (!usuario.isEnabled()) {
            throw error("cuenta_desactivada");
        }
        return usuario;
    }

    private OAuth2AuthenticationException error(String codigo) {
        return new OAuth2AuthenticationException(new OAuth2Error(codigo), codigo);
    }
}
