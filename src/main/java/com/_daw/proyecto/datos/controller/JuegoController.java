package com._daw.proyecto.datos.controller;

import com._daw.proyecto.datos.repository.JuegoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/juegos")
public class JuegoController {

    @Autowired
    private JuegoRepository juegoRepository;

    @GetMapping
    public String listarJuegos(
            @RequestParam(defaultValue = "0") int pagina,
            Model model) {

        if (pagina < 0) {
            pagina = 0;
        }

        model.addAttribute("juegos",
                juegoRepository.findAll(PageRequest.of(pagina, 10)));

        model.addAttribute("pagina", pagina);

        return "datos/juegos/lista";
    }
}