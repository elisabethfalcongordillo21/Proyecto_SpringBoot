package com._daw.proyecto.datos.controller;

import com._daw.proyecto.datos.model.EstadoPartido;
import com._daw.proyecto.datos.service.PartidoBusquedaService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Controller
@RequestMapping("/buscar")
@RequiredArgsConstructor
public class BusquedaPartidosController {

    private final PartidoBusquedaService partidoBusquedaService;

    @GetMapping
    public String buscar(@RequestParam(required = false) String texto,
                         @RequestParam(required = false) Long juegoId,
                         @RequestParam(required = false) EstadoPartido estado,
                         @RequestParam(required = false)
                         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                         @RequestParam(required = false)
                         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                         @RequestParam(defaultValue = "0") int pagina,
                         Model model) {
        model.addAttribute("pagina", partidoBusquedaService.buscar(
                juegoId, estado, texto, desde, hasta, pagina, 10));
        model.addAttribute("juegos", partidoBusquedaService.listarJuegos());
        model.addAttribute("estados", EstadoPartido.values());
        model.addAttribute("texto", texto);
        model.addAttribute("juegoId", juegoId);
        model.addAttribute("estado", estado);
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);
        return "datos/busqueda/lista";
    }
}
