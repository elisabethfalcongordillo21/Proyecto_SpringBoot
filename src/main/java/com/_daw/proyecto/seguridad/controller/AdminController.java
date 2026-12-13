package com._daw.proyecto.seguridad.controller;

import java.time.LocalDate;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriComponentsBuilder;

import com._daw.proyecto.seguridad.service.AdminService;
import com._daw.proyecto.seguridad.service.UsuarioAutenticado;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private static final int TAMANO = 10;

    private final AdminService adminService;

    @GetMapping
    public String panel(Model model) {
        model.addAttribute("estadisticas", adminService.estadisticas());
        model.addAttribute("actividad", adminService.actividad());
        return "admin/panel";
    }

    @GetMapping("/usuarios")
    public String usuarios(@RequestParam(defaultValue = "") String texto,
            @RequestParam(required = false) Boolean activo,
            @RequestParam(defaultValue = "recientes") String orden,
            @RequestParam(defaultValue = "0") int page, Model model) {
        Sort sort = switch (orden) {
            case "nombre" -> Sort.by("nombre", "apellidos");
            case "email" -> Sort.by("email");
            default -> Sort.by(Sort.Direction.DESC, "fechaRegistro");
        };
        model.addAttribute("usuarios",
                adminService.usuarios(texto, activo, PageRequest.of(Math.max(page, 0), TAMANO, sort)));
        model.addAttribute("texto", texto);
        model.addAttribute("activo", activo);
        model.addAttribute("orden", orden);
        model.addAttribute("urlPagina", UriComponentsBuilder.fromPath("/admin/usuarios")
                .queryParam("texto", texto)
                .queryParam("activo", activo == null ? "" : activo)
                .queryParam("orden", orden)
                .build().encode().toUriString());
        return "admin/usuarios";
    }

    @PostMapping("/usuarios/{id}/estado")
    public String cambiarEstado(@PathVariable Long id, @RequestParam boolean activo,
            @AuthenticationPrincipal UsuarioAutenticado actual, RedirectAttributes mensajes) {
        if (adminService.cambiarEstado(id, activo, actual.getIdUsuario())) {
            mensajes.addFlashAttribute("mensaje", activo ? "Usuario activado" : "Usuario desactivado");
        } else {
            mensajes.addFlashAttribute("error", "No puedes desactivar tu propia cuenta");
        }
        return "redirect:/admin/usuarios";
    }

    @GetMapping("/logs")
    public String logs(@RequestParam(defaultValue = "") String email,
            @RequestParam(defaultValue = "") String accion,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(defaultValue = "desc") String orden,
            @RequestParam(defaultValue = "0") int page, Model model) {
        Sort sort = Sort.by("asc".equals(orden) ? Sort.Direction.ASC : Sort.Direction.DESC, "fechaHora");
        model.addAttribute("logs",
                adminService.logs(email, accion, desde, hasta, PageRequest.of(Math.max(page, 0), TAMANO, sort)));
        model.addAttribute("acciones", adminService.acciones());
        model.addAttribute("email", email);
        model.addAttribute("accion", accion);
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);
        model.addAttribute("orden", orden);
        model.addAttribute("urlPagina", UriComponentsBuilder.fromPath("/admin/logs")
                .queryParam("email", email)
                .queryParam("accion", accion)
                .queryParam("desde", desde == null ? "" : desde)
                .queryParam("hasta", hasta == null ? "" : hasta)
                .queryParam("orden", orden)
                .build().encode().toUriString());
        return "admin/logs";
    }
}
