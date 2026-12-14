package com._daw.proyecto.torneos.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import com._daw.proyecto.datos.service.EnvioCorreo;

@Service
@Primary
public class EnvioCorreoMailtrap implements EnvioCorreo {

    @Autowired
    private EmailService emailService;

    @Override
    public boolean enviarCorreo(
            String destinatario,
            String asunto,
            String contenido
    ) {
        return emailService.enviarCorreo(
            destinatario,
            asunto,
            contenido
        );
    }
}