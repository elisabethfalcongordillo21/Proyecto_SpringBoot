package com._daw.proyecto.seguridad.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com._daw.proyecto.seguridad.model.Usuario;
import com._daw.proyecto.torneos.service.EmailService;

@Service
public class CorreoMailtrap implements CorreoSeguridad {

    @Autowired
    private EmailService emailService;

    @Override
    public void enviarConfirmacion(Usuario usuario, String enlace) {

        boolean enviado = emailService.enviarConfirmacion(
            usuario.getEmail(),
            usuario.getNombre(),
            enlace
        );

        if (!enviado) {
            System.out.println("Error al enviar el correo de confirmacion");
        }
    }

    @Override
    public void enviarRecuperacion(Usuario usuario, String enlace) {

        boolean enviado = emailService.enviarRecuperacion(
            usuario.getEmail(),
            usuario.getNombre(),
            enlace
        );

        if (!enviado) {
            System.out.println("Error al enviar el correo de recuperacion");
        }
    }

    @Override
    public void enviarBienvenida(Usuario usuario) {

        boolean enviado = emailService.enviarBienvenida(
            usuario.getEmail(),
            usuario.getNombre()
        );

        if (!enviado) {
            System.out.println("Error al enviar el correo de bienvenida");
        }
    }
}