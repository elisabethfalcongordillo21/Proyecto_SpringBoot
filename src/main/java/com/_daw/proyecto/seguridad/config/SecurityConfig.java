package com._daw.proyecto.seguridad.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Permisos por URL. Roles: ADMIN, USUARIO (registrado) e INVITADO.
 * El visitante sin sesión se trata como invitado: solo ve las páginas públicas.
 * Cualquier URL que no aparezca aquí exige haber iniciado sesión.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/login", "/registro", "/error", "/favicon.ico",
                        "/css/**", "/js/**", "/img/**").permitAll()

                // Solo administrador
                .requestMatchers("/admin/**", "/datos/importar/**",
                        "/torneo/nuevo", "/torneo/editar/**", "/torneo/guardar", "/torneo/eliminar/**",
                        "/torneo/cancelar/**", "/torneo/cerrar/**",
                        "/partido/generar/**", "/partido/resultado/**").hasRole("ADMIN")

                // Consulta pública (sin iniciar sesión)
                .requestMatchers(HttpMethod.GET,
                        "/torneo/lista", "/torneo/estadisticas", "/partido/lista/**", "/partido/cuadro/**",
                        "/equipos/**", "/jugadores/**", "/buscar/**", "/ofertas/**",
                        "/estadisticas/**", "/datos/estadisticas/**").permitAll()

                // Usuarios registrados
                .requestMatchers("/inscripcion/**", "/wishlist/**", "/torneo/pdf").hasAnyRole("ADMIN", "USUARIO")

                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")
                .usernameParameter("email")
                .passwordParameter("contrasena")
                .permitAll())
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout"));

        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        // Guarda las contraseñas como {bcrypt}...
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}
