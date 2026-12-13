package com._daw.proyecto.seguridad;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.FormLoginRequestBuilder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com._daw.proyecto.seguridad.repository.UsuarioRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SeguridadTests {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    private FormLoginRequestBuilder login(String email, String contrasena) {
        return formLogin().userParameter("email").passwordParam("contrasena")
                .user(email).password(contrasena);
    }

    @Test
    void paginasPublicas() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk());
        mvc.perform(get("/login")).andExpect(status().isOk());
        mvc.perform(get("/registro")).andExpect(status().isOk());
    }

    @Test
    void sinSesionNoSeEntraEnAdmin() throws Exception {
        mvc.perform(get("/admin")).andExpect(status().is3xxRedirection());
    }

    @Test
    void soloElAdministradorEntraEnAdmin() throws Exception {
        mvc.perform(get("/admin").with(user("u").roles("USUARIO"))).andExpect(status().isForbidden());
        // Aún no existe la página: el permiso pasa y responde 404
        mvc.perform(get("/admin").with(user("a").roles("ADMIN"))).andExpect(status().isNotFound());
    }

    @Test
    void loginCorrectoEIncorrecto() throws Exception {
        mvc.perform(login("admin@proyecto.com", "1234")).andExpect(authenticated().withRoles("ADMIN"));
        mvc.perform(login("admin@proyecto.com", "mal")).andExpect(unauthenticated());
    }

    @Test
    void laBarraMuestraElUsuario() throws Exception {
        var sesion = (org.springframework.mock.web.MockHttpSession) mvc
                .perform(login("usuario@proyecto.com", "1234")).andReturn().getRequest().getSession();
        mvc.perform(get("/").session(sesion))
                .andExpect(content().string(containsString("Cerrar sesión")))
                .andExpect(content().string(containsString("Usuario</span>")));
    }

    @Test
    void usuarioDesactivadoNoEntra() throws Exception {
        usuarioRepository.findByEmail("usuario@proyecto.com").orElseThrow().setActivo(false);
        mvc.perform(login("usuario@proyecto.com", "1234")).andExpect(unauthenticated());
    }

    @Test
    void registroCreaUsuarioConContrasenaCifrada() throws Exception {
        mvc.perform(post("/registro").with(csrf())
                        .param("nombre", "Nuevo").param("email", "Nuevo@Proyecto.com")
                        .param("contrasena", "secreta123").param("repetirContrasena", "secreta123"))
                .andExpect(redirectedUrl("/login?registrado"));

        var nuevo = usuarioRepository.findByEmail("nuevo@proyecto.com").orElseThrow();
        assertThat(nuevo.getContrasena()).startsWith("{bcrypt}");
        mvc.perform(login("nuevo@proyecto.com", "secreta123")).andExpect(authenticated().withRoles("USUARIO"));
    }

    @Test
    void registroConEmailRepetidoOContrasenasDistintas() throws Exception {
        mvc.perform(post("/registro").with(csrf())
                        .param("nombre", "X").param("email", "admin@proyecto.com")
                        .param("contrasena", "secreta123").param("repetirContrasena", "otra12345"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("registroForm", "email", "repetirContrasena"));
    }
}
