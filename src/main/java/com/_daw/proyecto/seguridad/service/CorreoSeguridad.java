package com._daw.proyecto.seguridad.service;

import com._daw.proyecto.seguridad.model.Usuario;

/**
 * Correos que necesita el módulo de seguridad. Al juntar las ramas se implementa
 * llamando a EmailService (enviarConfirmacion, enviarRecuperacion y enviarBienvenida).
 */
public interface CorreoSeguridad {

    void enviarConfirmacion(Usuario usuario, String enlace);

    void enviarRecuperacion(Usuario usuario, String enlace);

    void enviarBienvenida(Usuario usuario);
}
