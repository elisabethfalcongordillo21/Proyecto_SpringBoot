package com._daw.proyecto.torneos.service;

import com._daw.proyecto.torneos.entity.Torneo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import jakarta.mail.internet.MimeMessage;
import java.util.List;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private SpringTemplateEngine templateEngine;

    // Enviar correos electronicos en HTML
    public boolean enviarCorreo(String destinatario, String asunto, String contenido) {

        try {
            MimeMessage mensaje = mailSender.createMimeMessage();

            MimeMessageHelper helper = new MimeMessageHelper(mensaje, true, "UTF-8");

            helper.setFrom("torneos@example.com");
            helper.setTo(destinatario);
            helper.setSubject(asunto);
            helper.setText(contenido, true);

            mailSender.send(mensaje);

            return true;

        } catch (Exception e) {
            System.out.println("Error al enviar el correo: " + e.getMessage());
            return false;
        }
    }

    // Enviar correo de bienvenida
    public boolean enviarBienvenida(String destinatario, String nombre) {

        Context contexto = new Context();
        contexto.setVariable("nombre", nombre);

        String contenido = templateEngine.process("email/bienvenida", contexto);

        return enviarCorreo(destinatario, "Bienvenido a la plataforma", contenido);
    }

    // Enviar correo de confirmacion de cuenta
    public boolean enviarConfirmacion(String destinatario, String nombre, String enlace) {

        Context contexto = new Context();
        contexto.setVariable("nombre", nombre);
        contexto.setVariable("enlace", enlace);

        String contenido = templateEngine.process("email/confirmacion", contexto);

        return enviarCorreo(destinatario, "Confirma tu cuenta", contenido);
    }

    // Enviar correo de recuperacion de contraseña
    public boolean enviarRecuperacion(String destinatario, String nombre, String enlace) {

        Context contexto = new Context();
        contexto.setVariable("nombre", nombre);
        contexto.setVariable("enlace", enlace);

        String contenido = templateEngine.process("email/recuperacion", contexto);

        return enviarCorreo(destinatario, "Recuperacion de contraseña", contenido);
    }

    // Enviar resumen semanal de torneos
    public boolean enviarResumen(String destinatario, String nombre, List<Torneo> torneos) {

        Context contexto = new Context();
        contexto.setVariable("nombre", nombre);
        contexto.setVariable("torneos", torneos);

        String contenido = templateEngine.process("email/resumen", contexto);

        return enviarCorreo(destinatario, "Resumen semanal de torneos", contenido);
    }
}