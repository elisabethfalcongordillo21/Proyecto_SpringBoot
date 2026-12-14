package com._daw.proyecto.seguridad;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

/** Con claves falsas: comprueba los botones y que se redirige al proveedor. */
@SpringBootTest(properties = {
        "GOOGLE_CLIENT_ID=prueba", "GOOGLE_CLIENT_SECRET=prueba",
        "GITHUB_CLIENT_ID=prueba", "GITHUB_CLIENT_SECRET=prueba",
        // Base de datos propia para no chocar con la de los otros tests
        "spring.datasource.url=jdbc:h2:mem:oauthdb;DB_CLOSE_DELAY=-1"
})
@AutoConfigureMockMvc
class OAuthTests {

    @Autowired
    private MockMvc mvc;

    @Test
    void botonesYRedireccion() throws Exception {
        mvc.perform(get("/login"))
                .andExpect(content().string(containsString("/oauth2/authorization/google")))
                .andExpect(content().string(containsString("/oauth2/authorization/github")));
        mvc.perform(get("/oauth2/authorization/google"))
                .andExpect(header().string("Location", startsWith("https://accounts.google.com/")));
        mvc.perform(get("/oauth2/authorization/github"))
                .andExpect(header().string("Location", startsWith("https://github.com/login/oauth/authorize")));
    }
}
