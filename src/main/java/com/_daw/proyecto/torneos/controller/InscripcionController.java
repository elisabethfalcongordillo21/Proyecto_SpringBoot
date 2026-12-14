package com._daw.proyecto.torneos.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.data.domain.PageRequest;

import com._daw.proyecto.torneos.entity.Torneo;
import com._daw.proyecto.torneos.entity.Inscripcion;
import com._daw.proyecto.torneos.enums.EstadoTorneo;
import com._daw.proyecto.torneos.service.TorneoService;
import com._daw.proyecto.torneos.service.InscripcionService;
import com._daw.proyecto.seguridad.repository.UsuarioRepository;

@Controller
@RequestMapping("/inscripcion")
public class InscripcionController {

    @Autowired
    private InscripcionService inscripcionService;

    @Autowired
    private TorneoService torneoService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    // Listar las inscripciones de un torneo
    @GetMapping("/lista/{idTorneo}")
    public String listar(
            @PathVariable Long idTorneo,
            @RequestParam(defaultValue = "0") int pagina,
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

        model.addAttribute("inscripciones",
            inscripcionService.listarInscripciones(
                idTorneo, PageRequest.of(pagina, 10)
            )
        );

        model.addAttribute("participantes",
            inscripcionService.contarParticipantes(idTorneo)
        );

        model.addAttribute("pagina", pagina);

        return "inscripcion/lista";
    }

    // Mostrar formulario de inscripcion
    @GetMapping("/nueva/{idTorneo}")
    public String nueva(@PathVariable Long idTorneo,
                        Model model,
                        RedirectAttributes ra) {

        Torneo torneo = torneoService.buscarPorId(idTorneo);

        // Comprobar que existe el torneo
        if (torneo == null) {
            ra.addFlashAttribute("error", "El torneo no existe");
            return "redirect:/torneo/lista";
        }

        // Comprobar que el torneo esta abierto
        if (torneo.getEstado() != EstadoTorneo.ABIERTO) {

            ra.addFlashAttribute("error",
                "Las inscripciones de este torneo estan cerradas");

            return "redirect:/inscripcion/lista/" + idTorneo;
        }

        // Comprobar que quedan plazas
        if (inscripcionService.contarParticipantes(idTorneo)
                >= torneo.getMaxParticipantes()) {

            ra.addFlashAttribute("error",
                "No quedan plazas disponibles");

            return "redirect:/inscripcion/lista/" + idTorneo;
        }

        model.addAttribute("torneo", torneo);

        // Mostrar solamente usuarios activos y confirmados
        model.addAttribute("usuarios",
            usuarioRepository.findByActivoTrueAndConfirmadoTrue()
        );

        return "inscripcion/formulario";
    }

    // Inscribir a un usuario
    @PostMapping("/guardar")
    public String guardar(@RequestParam Long idTorneo,
                          @RequestParam Long idUsuario,
                          RedirectAttributes ra) {

        if (inscripcionService.inscribirUsuario(idTorneo, idUsuario)) {

            ra.addFlashAttribute("mensaje",
                "Inscripcion realizada correctamente");

        } else {

            ra.addFlashAttribute("error",
                "No se ha podido realizar la inscripcion. "
                + "Comprueba las plazas, el usuario y el estado del torneo");
        }

        return "redirect:/inscripcion/lista/" + idTorneo;
    }

    // Cancelar una inscripcion
    @PostMapping("/cancelar/{id}")
    public String cancelar(@PathVariable Long id,
                           RedirectAttributes ra) {

        Inscripcion inscripcion = inscripcionService.buscarPorId(id);

        if (inscripcion == null) {
            ra.addFlashAttribute("error", "La inscripcion no existe");
            return "redirect:/torneo/lista";
        }

        Long idTorneo = inscripcion.getTorneo().getIdTorneo();

        if (inscripcionService.cancelarInscripcion(id)) {

            ra.addFlashAttribute("mensaje", "Inscripcion cancelada");

        } else {

            ra.addFlashAttribute("error",
                "No se puede cancelar la inscripcion");
        }

        return "redirect:/inscripcion/lista/" + idTorneo;
    }
}