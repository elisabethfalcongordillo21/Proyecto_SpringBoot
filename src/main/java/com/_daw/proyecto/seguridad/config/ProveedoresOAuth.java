package com._daw.proyecto.seguridad.config;

import java.util.ArrayList;
import java.util.List;

import org.springframework.core.env.Environment;
import org.springframework.security.config.oauth2.client.CommonOAuth2Provider;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.stereotype.Component;

/**
 * Google y GitHub se activan solo si existen sus variables de entorno
 * (GOOGLE_CLIENT_ID / GOOGLE_CLIENT_SECRET y GITHUB_CLIENT_ID / GITHUB_CLIENT_SECRET),
 * así el proyecto arranca aunque no se tengan las claves.
 */
@Component
public class ProveedoresOAuth {

    private final List<ClientRegistration> registros = new ArrayList<>();

    public ProveedoresOAuth(Environment entorno) {
        String id = entorno.getProperty("GOOGLE_CLIENT_ID", "");
        String secreto = entorno.getProperty("GOOGLE_CLIENT_SECRET", "");
        if (!id.isBlank() && !secreto.isBlank()) {
            registros.add(CommonOAuth2Provider.GOOGLE.getBuilder("google")
                    .clientId(id).clientSecret(secreto).build());
        }
        id = entorno.getProperty("GITHUB_CLIENT_ID", "");
        secreto = entorno.getProperty("GITHUB_CLIENT_SECRET", "");
        if (!id.isBlank() && !secreto.isBlank()) {
            registros.add(CommonOAuth2Provider.GITHUB.getBuilder("github")
                    .clientId(id).clientSecret(secreto).scope("read:user", "user:email").build());
        }
    }

    public List<ClientRegistration> getRegistros() {
        return registros;
    }
}
