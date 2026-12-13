package com._daw.proyecto.datos.service;

import org.springframework.stereotype.Service;

@Service
public class ConsolaEnvioCorreo implements EnvioCorreo {

    @Override
    public boolean enviarCorreo(
            String destinatario,
            String asunto,
            String contenido
    ) {
        System.out.println(
                "[EMAIL] "
                        + destinatario
                        + " | "
                        + asunto
                        + " | "
                        + contenido
        );
        return true;
    }
}
