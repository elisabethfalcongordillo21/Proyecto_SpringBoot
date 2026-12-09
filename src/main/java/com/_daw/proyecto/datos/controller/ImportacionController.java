package com._daw.proyecto.datos.controller;

import com._daw.proyecto.datos.dto.PandaScoreDtos.ImportResult;
import com._daw.proyecto.datos.repository.EquipoRepository;
import com._daw.proyecto.datos.repository.JugadorRepository;
import com._daw.proyecto.datos.service.PandaScoreService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/datos/importar")
public class ImportacionController {

    private final PandaScoreService pandaScoreService;
    private final EquipoRepository equipoRepository;
    private final JugadorRepository jugadorRepository;

    public ImportacionController(PandaScoreService pandaScoreService,
                                 EquipoRepository equipoRepository,
                                 JugadorRepository jugadorRepository) {
        this.pandaScoreService = pandaScoreService;
        this.equipoRepository = equipoRepository;
        this.jugadorRepository = jugadorRepository;
    }

    @PostMapping("/equipos")
    public ImportResult importarEquipos(@RequestParam(defaultValue = "lol") String juego,
                                        @RequestParam(defaultValue = "1") int paginas) {
        int limite = Math.min(Math.max(paginas, 1), 10); // tope de seguridad por la cuota
        return pandaScoreService.importarEquipos(juego, limite);
    }

    @GetMapping("/estado")
    public Map<String, Long> estado() {
        return Map.of("equipos", equipoRepository.count(),
                      "jugadores", jugadorRepository.count());
    }
}