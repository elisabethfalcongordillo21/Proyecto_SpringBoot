package com._daw.proyecto.datos.controller;

import com._daw.proyecto.datos.service.EquipoService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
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
                         @PageableDefault(size = 12, sort = "nombre") Pageable pageable,
                         Model model) {
        model.addAttribute("pagina", equipoService.listar(texto, pageable));
        model.addAttribute("texto", texto);
        return "datos/equipos/lista";
    }

    @GetMapping("/{id}")
    public String ficha(@PathVariable Long id,
                        @Qualifier("jugadores") @PageableDefault(size = 10, sort = "alias") Pageable jugadoresPageable,
                        @Qualifier("partidos") @PageableDefault(size = 5, sort = "fechaPartido", direction = org.springframework.data.domain.Sort.Direction.DESC) Pageable partidosPageable,
                        Model model) {
        model.addAttribute("equipo", equipoService.obtener(id));
        model.addAttribute("jugadores", equipoService.jugadoresDe(id, jugadoresPageable));
        model.addAttribute("partidos", equipoService.partidosDe(id, partidosPageable));
        return "datos/equipos/ficha";
    }
}