package com._daw.proyecto.seguridad.service;

import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.authentication.event.LogoutSuccessEvent;
import org.springframework.stereotype.Component;

import com._daw.proyecto.seguridad.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;

/** Registra en auditoría los inicios y cierres de sesión. */
@Component
@RequiredArgsConstructor
public class AccesoAuditListener {

    private final UsuarioRepository usuarioRepository;
    private final AuditService auditService;

    @EventListener
    public void alIniciarSesion(AuthenticationSuccessEvent evento) {
        registrar(evento.getAuthentication().getName(), "LOGIN", "Inicio de sesión correcto");
    }

    @EventListener
    public void alFallar(AbstractAuthenticationFailureEvent evento) {
        registrar(evento.getAuthentication().getName(), "LOGIN_FALLIDO", "Intento de inicio de sesión fallido");
    }

    @EventListener
    public void alCerrarSesion(LogoutSuccessEvent evento) {
        registrar(evento.getAuthentication().getName(), "LOGOUT", "Cierre de sesión");
    }

    private void registrar(String email, String accion, String descripcion) {
        auditService.registrar(usuarioRepository.findByEmail(email).orElse(null), accion, descripcion);
    }
}
