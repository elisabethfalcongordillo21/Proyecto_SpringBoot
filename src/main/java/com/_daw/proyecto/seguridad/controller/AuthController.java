package com._daw.proyecto.seguridad.controller;

import java.nio.charset.StandardCharsets;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com._daw.proyecto.seguridad.config.ProveedoresOAuth;
import com._daw.proyecto.seguridad.service.CuentaService;
import com._daw.proyecto.seguridad.service.RegistroService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final RegistroService registroService;
    private final CuentaService cuentaService;
    private final ProveedoresOAuth proveedores;

    @GetMapping("/login")
    public String login(Model model) {
        model.addAttribute("proveedores", proveedores.getRegistros());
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
        validarContrasena(contrasena, registroForm.getRepetirContrasena(), errores);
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

    @GetMapping("/confirmar")
    public String confirmar(@RequestParam String token) {
        return cuentaService.confirmar(token) ? "redirect:/login?confirmado" : "redirect:/login?enlaceInvalido";
    }

    @GetMapping("/reenviar-confirmacion")
    public String formularioReenvio(Model model) {
        model.addAttribute("accion", "/reenviar-confirmacion");
        model.addAttribute("titulo", "Reenviar confirmación");
        return "auth/email";
    }

    @PostMapping("/reenviar-confirmacion")
    public String reenviar(@RequestParam String email) {
        cuentaService.reenviarConfirmacion(email);
        return "redirect:/login?correoEnviado";
    }

    @GetMapping("/recuperar")
    public String formularioRecuperar(Model model) {
        model.addAttribute("accion", "/recuperar");
        model.addAttribute("titulo", "Recuperar contraseña");
        return "auth/email";
    }

    @PostMapping("/recuperar")
    public String recuperar(@RequestParam String email) {
        cuentaService.solicitarRecuperacion(email);
        return "redirect:/login?correoEnviado";
    }

    @GetMapping("/restablecer")
    public String formularioRestablecer(@RequestParam String token, Model model) {
        if (!cuentaService.tokenRecuperacionValido(token)) {
            return "redirect:/login?enlaceInvalido";
        }
        model.addAttribute("token", token);
        model.addAttribute("contrasenaForm", new ContrasenaForm());
        return "auth/restablecer";
    }

    @PostMapping("/restablecer")
    public String restablecer(@RequestParam String token, @Valid @ModelAttribute ContrasenaForm contrasenaForm,
            BindingResult errores, Model model) {
        validarContrasena(contrasenaForm.getContrasena(), contrasenaForm.getRepetirContrasena(), errores);
        if (errores.hasErrors()) {
            model.addAttribute("token", token);
            return "auth/restablecer";
        }
        return cuentaService.restablecer(token, contrasenaForm.getContrasena())
                ? "redirect:/login?restablecida"
                : "redirect:/login?enlaceInvalido";
    }

    private void validarContrasena(String contrasena, String repetida, BindingResult errores) {
        if (contrasena == null) {
            return;
        }
        if (!contrasena.equals(repetida)) {
            errores.rejectValue("repetirContrasena", "distinta", "Las contraseñas no coinciden");
        }
        // BCrypt no admite más de 72 bytes (las tildes y emojis ocupan más de uno)
        if (contrasena.getBytes(StandardCharsets.UTF_8).length > 72) {
            errores.rejectValue("contrasena", "larga", "La contraseña es demasiado larga");
        }
    }
}
