package com._daw.proyecto.torneos.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.data.domain.PageRequest;

import jakarta.servlet.http.HttpServletRequest;

import com._daw.proyecto.torneos.entity.Torneo;
import com._daw.proyecto.torneos.entity.PartidoTorneo;
import com._daw.proyecto.torneos.enums.EstadoPartido;
import com._daw.proyecto.torneos.enums.EstadoTorneo;
import com._daw.proyecto.torneos.service.TorneoService;
import com._daw.proyecto.torneos.service.PartidoTorneoService;

@Controller
@RequestMapping("/partido")
public class PartidoTorneoController {

    @Autowired
    private PartidoTorneoService partidoService;

    @Autowired
    private TorneoService torneoService;

    // Listar los partidos de un torneo
    @GetMapping("/lista/{idTorneo}")
    public String listar(
            @PathVariable Long idTorneo,
            @RequestParam(defaultValue = "0") int pagina,
            HttpServletRequest peticion,
            Model model,
            RedirectAttributes ra) {

        Torneo torneo = torneoService.buscarPorId(idTorneo);

        if (torneo == null) {
            ra.addFlashAttribute("error", "El torneo no existe");
            return "redirect:/torneo/lista";
        }

        if (pagina < 0) {
            pagina = 0;
        }

        model.addAttribute("torneo", torneo);

        model.addAttribute("partidos",
            partidoService.listarPartidos(
                idTorneo, PageRequest.of(pagina, 10)
            )
        );

        model.addAttribute("pagina", pagina);
        model.addAttribute("esAdmin", peticion.isUserInRole("ADMIN"));

        return "partido/lista";
    }

    // Generar los enfrentamientos
    @PostMapping("/generar/{idTorneo}")
    public String generar(@PathVariable Long idTorneo,
                          RedirectAttributes ra) {

        if (partidoService.generarPartidos(idTorneo)) {

            ra.addFlashAttribute("mensaje",
                "Partidos generados correctamente");

        } else {

            ra.addFlashAttribute("error",
                "No se han podido generar los partidos. "
                + "Comprueba el estado y el numero de participantes.");

        }

        return "redirect:/partido/lista/" + idTorneo;
    }

    // Mostrar formulario de resultado
    @GetMapping("/resultado/{id}")
    public String resultado(@PathVariable Long id,
                            Model model,
                            RedirectAttributes ra) {

        PartidoTorneo partido = partidoService.buscarPorId(id);

        if (partido == null) {
            ra.addFlashAttribute("error", "El partido no existe");
            return "redirect:/torneo/lista";
        }

        Long idTorneo = partido.getTorneo().getIdTorneo();

        // Comprobar el estado del torneo
        if (partido.getTorneo().getEstado() != EstadoTorneo.EN_CURSO) {

            ra.addFlashAttribute("error",
                "El torneo no esta en curso");

            return "redirect:/partido/lista/" + idTorneo;
        }

        // Comprobar el estado del partido
        if (partido.getEstado() == EstadoPartido.FINALIZADO ||
            partido.getEstado() == EstadoPartido.CANCELADO) {

            ra.addFlashAttribute("error",
                "No se puede modificar este partido");

            return "redirect:/partido/lista/" + idTorneo;
        }

        // Comprobar que tiene ambos participantes
        if (partido.getParticipante1() == null ||
            partido.getParticipante2() == null) {

            ra.addFlashAttribute("error",
                "El partido todavia no tiene ambos participantes");

            return "redirect:/partido/lista/" + idTorneo;
        }

        model.addAttribute("partido", partido);

        return "partido/resultado";
    }

    // Guardar el resultado
    @PostMapping("/resultado/{id}")
    public String guardarResultado(
            @PathVariable Long id,
            @RequestParam int puntos1,
            @RequestParam int puntos2,
            RedirectAttributes ra) {

        PartidoTorneo partido = partidoService.buscarPorId(id);

        if (partido == null) {
            ra.addFlashAttribute("error", "El partido no existe");
            return "redirect:/torneo/lista";
        }

        Long idTorneo = partido.getTorneo().getIdTorneo();

        if (partidoService.guardarResultado(id, puntos1, puntos2)) {

            ra.addFlashAttribute("mensaje",
                "Resultado guardado correctamente");

        } else {

            ra.addFlashAttribute("error",
                "El resultado no es valido. "
                + "No se permiten empates ni puntuaciones negativas.");

        }

        return "redirect:/partido/lista/" + idTorneo;
    }

    // Mostrar el cuadro del torneo
    @GetMapping("/cuadro/{idTorneo}")
    public String cuadro(@PathVariable Long idTorneo,
                         Model model,
                         RedirectAttributes ra) {

        Torneo torneo = torneoService.buscarPorId(idTorneo);

        if (torneo == null) {
            ra.addFlashAttribute("error", "El torneo no existe");
            return "redirect:/torneo/lista";
        }

        model.addAttribute("torneo", torneo);

        model.addAttribute("partidos",
            partidoService.obtenerCuadro(idTorneo)
        );

        return "partido/cuadro";
    }
}