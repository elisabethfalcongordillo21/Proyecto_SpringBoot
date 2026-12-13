package com._daw.proyecto.datos.service;

public interface EnvioCorreo {

    boolean enviarCorreo(
            String destinatario,
            String asunto,
            String contenido
    );
}
