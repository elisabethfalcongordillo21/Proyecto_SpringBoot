package com._daw.proyecto.datos.controller;

import com._daw.proyecto.datos.model.EstadoPartido;
import com._daw.proyecto.datos.service.PartidoBusquedaService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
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
                         @PageableDefault(size = 10, sort = "fechaPartido", direction = Sort.Direction.DESC) Pageable pageable,
                         Model model) {
        model.addAttribute("orden", pageable.getSort().stream()
                .anyMatch(o -> o.isAscending()) ? "fechaPartido,asc" : "fechaPartido,desc");
        model.addAttribute("pagina", partidoBusquedaService.buscar(
                juegoId, estado, texto, desde, hasta, pageable));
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
