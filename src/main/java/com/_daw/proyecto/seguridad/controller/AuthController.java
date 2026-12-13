package com._daw.proyecto.seguridad.controller;

import java.nio.charset.StandardCharsets;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com._daw.proyecto.seguridad.service.RegistroService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final RegistroService registroService;

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/registro")
    public String formularioRegistro(Model model) {
        model.addAttribute("registroForm", new RegistroForm());
        return "auth/registro";
    }

    @PostMapping("/registro")
    public String registrar(@Valid @ModelAttribute RegistroForm registroForm, BindingResult errores) {
        String contrasena = registroForm.getContrasena();
        if (contrasena != null) {
            if (!contrasena.equals(registroForm.getRepetirContrasena())) {
                errores.rejectValue("repetirContrasena", "distinta", "Las contraseñas no coinciden");
            }
            // BCrypt no admite más de 72 bytes (las tildes y emojis ocupan más de uno)
            if (contrasena.getBytes(StandardCharsets.UTF_8).length > 72) {
                errores.rejectValue("contrasena", "larga", "La contraseña es demasiado larga");
            }
        }
        if (!errores.hasFieldErrors("email") && registroService.existeEmail(registroForm.getEmail())) {
            errores.rejectValue("email", "repetido", "Ya existe una cuenta con ese email");
        }
        if (errores.hasErrors()) {
            return "auth/registro";
        }

        registroService.registrar(registroForm.getNombre(), registroForm.getApellidos(),
                registroForm.getEmail(), contrasena);
        return "redirect:/login?registrado";
    }
}
