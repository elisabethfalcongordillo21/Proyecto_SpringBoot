package com._daw.proyecto.seguridad.controller;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegistroForm {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "Máximo 100 caracteres")
    private String nombre;

    @Size(max = 150, message = "Máximo 150 caracteres")
    private String apellidos;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email no es válido")
    @Size(max = 150, message = "Máximo 150 caracteres")
    private String email;

    @Size(min = 8, max = 60, message = "La contraseña debe tener entre 8 y 60 caracteres")
    @NotBlank(message = "La contraseña es obligatoria")
    private String contrasena;

    private String repetirContrasena;
}
