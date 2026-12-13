package com._daw.proyecto.datos.controller;

import com._daw.proyecto.datos.dto.EquiposPorJuegoDTO;
import com._daw.proyecto.datos.service.EquipoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class EstadisticasController {

    private final EquipoService equipoService;

    // Datos del gráfico (JSON)
    @GetMapping("/datos/estadisticas/equipos-por-juego")
    @ResponseBody
    public List<EquiposPorJuegoDTO> equiposPorJuego() {
        return equipoService.equiposPorJuego();
    }

    // Página que muestra el gráfico
    @GetMapping("/estadisticas/equipos")
    public String paginaGrafico() {
        return "datos/estadisticas/equipos";
    }
}
