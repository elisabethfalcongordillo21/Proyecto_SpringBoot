package com._daw.proyecto.seguridad.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;

import com._daw.proyecto.seguridad.repository.UsuarioRepository;
import com._daw.proyecto.seguridad.service.OAuthUsuarioService;

/**
 * Permisos por URL. Roles: ADMIN, USUARIO (registrado) e INVITADO.
 * El visitante sin sesión se trata como invitado: solo ve las páginas públicas.
 * Cualquier URL que no aparezca aquí exige haber iniciado sesión.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

        @Bean
        SecurityFilterChain filterChain(HttpSecurity http, ProveedoresOAuth proveedores,
                        OAuthUsuarioService oauth, UsuarioRepository usuarioRepository) throws Exception {
                http
                                .authorizeHttpRequests(auth -> auth
                                                .requestMatchers("/", "/login", "/registro", "/confirmar",
                                                                "/reenviar-confirmacion",
                                                                "/recuperar", "/restablecer", "/error", "/favicon.ico",
                                                                "/css/**", "/js/**", "/img/**")
                                                .permitAll()

                                                // Solo administrador
                                                .requestMatchers("/admin/**", "/datos/importar/**",
                                                                "/torneo/nuevo", "/torneo/editar/**", "/torneo/guardar",
                                                                "/torneo/eliminar/**",
                                                                "/torneo/cancelar/**", "/torneo/cerrar/**",
                                                                "/partido/generar/**", "/partido/resultado/**")
                                                .hasRole("ADMIN")

                                                // Consulta pública (sin iniciar sesión)
                                                .requestMatchers(HttpMethod.GET,
                                                                "/torneo/lista", "/torneo/estadisticas",
                                                                "/partido/lista/**", "/partido/cuadro/**",
                                                                "/equipos/**", "/jugadores/**", "/buscar/**",
                                                                "/ofertas/**",
                                                                "/juegos", "/juegos/**",
                                                                "/estadisticas/**", "/datos/estadisticas/**")
                                                .permitAll()

                                                // Usuarios registrados
                                                .requestMatchers("/perfil/**", "/fotos/**", "/inscripcion/**",
                                                                "/wishlist/**", "/torneo/pdf")
                                                .hasAnyRole("ADMIN", "USUARIO")

                                                .anyRequest().authenticated())
                                .formLogin(form -> form
                                                .loginPage("/login")
                                                .usernameParameter("email")
                                                .passwordParameter("contrasena")
                                                .failureHandler((peticion, respuesta, error) -> respuesta
                                                                .sendRedirect(peticion.getContextPath()
                                                                                + (error instanceof LockedException
                                                                                                ? "/login?sinConfirmar"
                                                                                                : "/login?error")))
                                                .permitAll())
                                .addFilterBefore(new CuentaActivaFilter(usuarioRepository), AuthorizationFilter.class)
                                .logout(logout -> logout
                                                .logoutSuccessUrl("/login?logout"));

                if (!proveedores.getRegistros().isEmpty()) {
                        http.oauth2Login(login -> login
                                        .clientRegistrationRepository(
                                                        new InMemoryClientRegistrationRepository(
                                                                        proveedores.getRegistros()))
                                        .loginPage("/login")
                                        .failureUrl("/login?errorExterno")
                                        .userInfoEndpoint(info -> info
                                                        .oidcUserService(oauth::google)
                                                        .userService(oauth::github)));
                }

                return http.build();
        }

        @Bean
        PasswordEncoder passwordEncoder() {
                // Guarda las contraseñas como {bcrypt}...
                return PasswordEncoderFactories.createDelegatingPasswordEncoder();
        }
}
