package com._daw.proyecto.torneos.service;

import com._daw.proyecto.torneos.entity.Torneo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.util.HashMap;
import java.util.Map;
import java.util.List;

@Service
public class EmailService {

    @Autowired
    private SpringTemplateEngine templateEngine;

    @Value("${mailtrap.api.key}")
    private String apiKey;

    @Value("${mailtrap.api.url}")
    private String urlApi;

    // Enviar correos electronicos mediante la API de Mailtrap
    public boolean enviarCorreo(String destinatario, String asunto, String contenido) {

        try {

            if (apiKey.isEmpty()) {
                System.out.println("No se ha configurado la API Key de Mailtrap");
                return false;
            }

            RestClient cliente = RestClient.create();

            // Datos del remitente
            Map<String, String> remitente = new HashMap<>();
            remitente.put("email", "torneos@example.com");
            remitente.put("name", "GameStock");

            // Datos del destinatario
            Map<String, String> receptor = new HashMap<>();
            receptor.put("email", destinatario);

            // Contenido del correo
            Map<String, Object> mensaje = new HashMap<>();
            mensaje.put("from", remitente);
            mensaje.put("to", List.of(receptor));
            mensaje.put("subject", asunto);
            mensaje.put("html", contenido);

            // Peticion POST a la API de Mailtrap
            cliente.post()
                    .uri(urlApi)
                    .header("Authorization", "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(mensaje)
                    .retrieve()
                    .toBodilessEntity();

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