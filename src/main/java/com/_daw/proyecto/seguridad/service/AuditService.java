package com._daw.proyecto.seguridad.service;

import com._daw.proyecto.seguridad.entity.Usuario;

public interface AuditService {

    /**
     * Registra una acción realizada en la aplicación.
     *
     * @param usuario     usuario que realiza la acción (puede ser null, p. ej. login fallido)
     * @param accion      tipo de acción, p. ej. "LOGIN", "REGISTRO"
     * @param descripcion detalle opcional de la acción
     */
    void registrar(Usuario usuario, String accion, String descripcion);
}
