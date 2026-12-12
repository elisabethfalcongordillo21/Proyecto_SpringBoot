package com._daw.proyecto.datos.controller;

import com._daw.proyecto.datos.service.OfertaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

@Controller
@RequestMapping("/ofertas")
@RequiredArgsConstructor
public class OfertaController {

    private final OfertaService ofertaService;

    @GetMapping
    public String listar(@RequestParam(required = false) String texto,
                         @RequestParam(required = false) String tienda,
                         @RequestParam(required = false) BigDecimal precioMax,
                         @RequestParam(required = false) BigDecimal descuentoMin,
                         @RequestParam(defaultValue = "recientes") String orden,
                         @RequestParam(defaultValue = "0") int page,
                         Model model) {
        model.addAttribute("pagina", ofertaService.buscar(texto, tienda, precioMax, descuentoMin, orden, page));
        model.addAttribute("tiendas", ofertaService.listarTiendas());
        model.addAttribute("texto", texto);
        model.addAttribute("tienda", tienda);
        model.addAttribute("precioMax", precioMax);
        model.addAttribute("descuentoMin", descuentoMin);
        model.addAttribute("orden", orden);
        return "datos/ofertas/lista";
    }
}