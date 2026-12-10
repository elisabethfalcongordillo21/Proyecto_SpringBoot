package com._daw.proyecto.datos.controller;

import com._daw.proyecto.datos.service.EquipoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/equipos")
@RequiredArgsConstructor
public class EquipoController {

    private final EquipoService equipoService;

    @GetMapping
    public String listar(@RequestParam(defaultValue = "") String texto,
                         @RequestParam(defaultValue = "0") int pagina,
                         Model model) {
        model.addAttribute("pagina", equipoService.listar(texto, pagina, 12));
        model.addAttribute("texto", texto);
        return "datos/equipos/lista";
    }

    @GetMapping("/{id}")
    public String ficha(@PathVariable Long id,
                        @RequestParam(defaultValue = "0") int pagina,
                        Model model) {
        model.addAttribute("equipo", equipoService.obtener(id));
        model.addAttribute("jugadores", equipoService.jugadoresDe(id));
        model.addAttribute("partidos", equipoService.partidosDe(id, pagina, 5));
        return "datos/equipos/ficha";
    }
}