package com._daw.proyecto.datos.controller;

import com._daw.proyecto.datos.service.EquipoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/jugadores")
@RequiredArgsConstructor
public class JugadorController {
    private final EquipoService equipoService;

    @GetMapping("/{id}")
    public String ficha(
            @PathVariable Long id,
            Model model
    ) {
        model.addAttribute(
                "jugador",
                equipoService.obtenerJugador(id)
        );
        return "datos/jugadores/ficha";
    }
}
