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
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.userdetails.UserDetailsService;

import com._daw.proyecto.seguridad.repository.AuditLogRepository;
import com._daw.proyecto.seguridad.repository.ConfirmationTokenRepository;
import com._daw.proyecto.seguridad.repository.PasswordResetTokenRepository;
import com._daw.proyecto.seguridad.service.CuentaExternaService;
import com._daw.proyecto.seguridad.service.CuentaService;

import com._daw.proyecto.seguridad.repository.UsuarioRepository;

@SpringBootTest(properties = "app.fotos-dir=target/fotos-test")
@AutoConfigureMockMvc
@Transactional
class SeguridadTests {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private UserDetailsService detalles;

    @Autowired
    private ConfirmationTokenRepository confirmaciones;

    @Autowired
    private PasswordResetTokenRepository recuperaciones;

    @Autowired
    private AuditLogRepository logs;

    @Autowired
    private CuentaService cuentaService;

    @Autowired
    private CuentaExternaService cuentaExternaService;

    private MockHttpSession sesion(String email) throws Exception {
        return (MockHttpSession) mvc.perform(login(email, "1234")).andReturn().getRequest().getSession();
    }

    private Long id(String email) {
        return usuarioRepository.findByEmail(email).orElseThrow().getIdUsuario();
    }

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
        mvc.perform(get("/admin").with(user(detalles.loadUserByUsername("admin@proyecto.com"))))
                .andExpect(status().isOk());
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
        // Sin confirmar no entra; con el enlace (de un solo uso) sí
        mvc.perform(login("nuevo@proyecto.com", "secreta123")).andExpect(redirectedUrl("/login?sinConfirmar"));
        String token = confirmaciones.findByUsuarioIdUsuarioAndUtilizadoFalse(nuevo.getIdUsuario())
                .getFirst().getToken();
        mvc.perform(get("/confirmar").param("token", token)).andExpect(redirectedUrl("/login?confirmado"));
        mvc.perform(get("/confirmar").param("token", token)).andExpect(redirectedUrl("/login?enlaceInvalido"));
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

    @Test
    void recuperarContrasena() throws Exception {
        mvc.perform(post("/recuperar").with(csrf()).param("email", "usuario@proyecto.com"))
                .andExpect(redirectedUrl("/login?correoEnviado"));
        // Un email que no existe responde igual
        mvc.perform(post("/recuperar").with(csrf()).param("email", "nadie@proyecto.com"))
                .andExpect(redirectedUrl("/login?correoEnviado"));
        String token = recuperaciones.findByUsuarioIdUsuarioAndUtilizadoFalse(id("usuario@proyecto.com"))
                .getFirst().getToken();

        mvc.perform(get("/restablecer").param("token", token)).andExpect(status().isOk());
        mvc.perform(post("/restablecer").with(csrf()).param("token", token)
                        .param("contrasena", "nueva12345").param("repetirContrasena", "nueva12345"))
                .andExpect(redirectedUrl("/login?restablecida"));
        mvc.perform(login("usuario@proyecto.com", "nueva12345")).andExpect(authenticated());
        mvc.perform(get("/restablecer").param("token", token))
                .andExpect(redirectedUrl("/login?enlaceInvalido"));
    }

    @Test
    void tokenCaducadoNoSirve() {
        cuentaService.solicitarRecuperacion("usuario@proyecto.com");
        var token = recuperaciones.findByUsuarioIdUsuarioAndUtilizadoFalse(id("usuario@proyecto.com")).getFirst();
        token.setFechaExpiracion(java.time.LocalDateTime.now().minusMinutes(1));
        assertThat(cuentaService.restablecer(token.getToken(), "nueva12345")).isFalse();
    }

    @Test
    void panelDeAdministracion() throws Exception {
        MockHttpSession admin = sesion("admin@proyecto.com");
        mvc.perform(get("/admin").session(admin)).andExpect(status().isOk())
                .andExpect(content().string(containsString("graficoAcciones")));
        mvc.perform(get("/admin/usuarios").session(admin).param("texto", "prueba").param("activo", "true"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("usuario@proyecto.com")));
        mvc.perform(get("/admin/logs").session(admin).param("email", "admin").param("accion", "LOGIN")
                        .param("desde", java.time.LocalDate.now().toString()).param("hasta", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("admin@proyecto.com")));
    }

    @Test
    void desactivarCierraLaSesionAbierta() throws Exception {
        MockHttpSession admin = sesion("admin@proyecto.com");
        MockHttpSession afectado = sesion("usuario@proyecto.com");

        mvc.perform(post("/admin/usuarios/{id}/estado", id("usuario@proyecto.com")).session(admin).with(csrf())
                .param("activo", "false")).andExpect(redirectedUrl("/admin/usuarios"));
        mvc.perform(get("/perfil").session(afectado)).andExpect(redirectedUrl("/login?error"));

        // El administrador no puede desactivarse a sí mismo
        mvc.perform(post("/admin/usuarios/{id}/estado", id("admin@proyecto.com")).session(admin).with(csrf())
                .param("activo", "false"));
        assertThat(usuarioRepository.findByEmail("admin@proyecto.com").orElseThrow().getActivo()).isTrue();
    }

    @Test
    void panelPersonalGuardaDatosYFoto() throws Exception {
        MockHttpSession sesion = sesion("usuario@proyecto.com");
        var png = new java.io.ByteArrayOutputStream();
        javax.imageio.ImageIO.write(new java.awt.image.BufferedImage(5, 5,
                java.awt.image.BufferedImage.TYPE_INT_RGB), "png", png);

        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart("/perfil")
                        .file(new MockMultipartFile("foto", "yo.png", "image/png", png.toByteArray()))
                        .param("nombre", "Cambiado").session(sesion).with(csrf()))
                .andExpect(redirectedUrl("/perfil?guardado"));

        var usuario = usuarioRepository.findByEmail("usuario@proyecto.com").orElseThrow();
        assertThat(usuario.getNombre()).isEqualTo("Cambiado");
        mvc.perform(get("/fotos/{f}", usuario.getFoto()).session(sesion)).andExpect(status().isOk());
        mvc.perform(get("/perfil").session(sesion)).andExpect(content().string(containsString("EDITAR_PERFIL")));

        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart("/perfil")
                        .file(new MockMultipartFile("foto", "virus.png", "image/png", "<script>".getBytes()))
                        .param("nombre", "Cambiado").session(sesion).with(csrf()))
                .andExpect(content().string(containsString("no es una imagen")));
    }

    @Test
    void elInvitadoNoTienePanel() throws Exception {
        mvc.perform(get("/perfil").session(sesion("invitado@proyecto.com"))).andExpect(status().isForbidden());
    }

    @Test
    void laAuditoriaSeGuarda() throws Exception {
        long antes = logs.count();
        sesion("admin@proyecto.com");
        assertThat(logs.count()).isGreaterThan(antes);
    }

    @Test
    void entrarConProveedorExterno() {
        var nuevo = cuentaExternaService.acceder("github", "77", "Externo@Proyecto.com", "Externo");
        assertThat(nuevo.getUsername()).isEqualTo("externo@proyecto.com");
        assertThat(nuevo.getAuthorities()).extracting("authority").containsExactly("ROLE_USUARIO");
        assertThat(cuentaExternaService.acceder("github", "77", "otro@proyecto.com", "x").getIdUsuario())
                .isEqualTo(nuevo.getIdUsuario());

        // Cuenta previa sin confirmar: se anula la contraseña que puso quien la registró
        var previa = usuarioRepository.findByEmail("invitado@proyecto.com").orElseThrow();
        previa.setConfirmado(false);
        cuentaExternaService.acceder("google", "88", "invitado@proyecto.com", "x");
        assertThat(previa.getContrasena()).isNull();
        assertThat(previa.getConfirmado()).isTrue();
    }
}
