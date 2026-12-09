package com._daw.proyecto.datos.controller;

import com._daw.proyecto.datos.dto.PandaScoreDtos.ImportResult;
import com._daw.proyecto.datos.dto.PandaScoreDtos.PartidosResult;
import com._daw.proyecto.datos.repository.EquipoRepository;
import com._daw.proyecto.datos.repository.JugadorRepository;
import com._daw.proyecto.datos.repository.PartidoRealRepository;
import com._daw.proyecto.datos.service.PandaScorePartidosService;
import com._daw.proyecto.datos.service.PandaScoreService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/datos/importar")
public class ImportacionController {

    private final PandaScoreService pandaScoreService;
    private final PandaScorePartidosService partidosService;
    private final EquipoRepository equipoRepository;
    private final JugadorRepository jugadorRepository;
    private final PartidoRealRepository partidoRepository;

    public ImportacionController(PandaScoreService pandaScoreService,
                                 PandaScorePartidosService partidosService,
                                 EquipoRepository equipoRepository,
                                 JugadorRepository jugadorRepository,
                                 PartidoRealRepository partidoRepository) {
        this.pandaScoreService = pandaScoreService;
        this.partidosService = partidosService;
        this.equipoRepository = equipoRepository;
        this.jugadorRepository = jugadorRepository;
        this.partidoRepository = partidoRepository;
    }

    @PostMapping("/equipos")
    public ImportResult importarEquipos(@RequestParam(defaultValue = "lol") String juego,
                                        @RequestParam(defaultValue = "1") int paginas) {
        int limite = Math.min(Math.max(paginas, 1), 10);
        return pandaScoreService.importarEquipos(juego, limite);
    }

    @PostMapping("/partidos")
    public PartidosResult importarPartidos(@RequestParam(defaultValue = "lol") String juego,
                                           @RequestParam(defaultValue = "past") String tipo,
                                           @RequestParam(defaultValue = "1") int paginas) {
        int limite = Math.min(Math.max(paginas, 1), 10);
        return partidosService.importarPartidos(juego, tipo, limite);
    }

    @GetMapping("/estado")
    public Map<String, Long> estado() {
        return Map.of("equipos", equipoRepository.count(),
                      "jugadores", jugadorRepository.count(),
                      "partidos", partidoRepository.count());
    }
}