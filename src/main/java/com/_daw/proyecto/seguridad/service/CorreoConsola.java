package com._daw.proyecto.seguridad.service;

import org.springframework.stereotype.Service;

import com._daw.proyecto.seguridad.model.Usuario;

import lombok.extern.slf4j.Slf4j;

/** Sustituto temporal del correo: escribe el enlace en la consola. */
@Slf4j
@Service
public class CorreoConsola implements CorreoSeguridad {

    @Override
    public void enviarConfirmacion(Usuario usuario, String enlace) {
        log.info("[CORREO] Confirmación para {}: {}", usuario.getEmail(), enlace);
    }

    @Override
    public void enviarRecuperacion(Usuario usuario, String enlace) {
        log.info("[CORREO] Recuperación para {}: {}", usuario.getEmail(), enlace);
    }

    @Override
    public void enviarBienvenida(Usuario usuario) {
        log.info("[CORREO] Bienvenida para {}", usuario.getEmail());
    }
}
