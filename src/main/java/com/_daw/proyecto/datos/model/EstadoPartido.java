package com._daw.proyecto.datos.model;

public enum EstadoPartido {
    NO_INICIADO, EN_CURSO, FINALIZADO, CANCELADO, APLAZADO;

    public static EstadoPartido desdeApi(String status) {
        if (status == null) {
            return NO_INICIADO;
        }
        return switch (status) {
            case "running" -> EN_CURSO;
            case "finished" -> FINALIZADO;
            case "canceled" -> CANCELADO;
            case "postponed" -> APLAZADO;
            default -> NO_INICIADO; // "not_started" y cualquier valor desconocido
        };
    }
}
