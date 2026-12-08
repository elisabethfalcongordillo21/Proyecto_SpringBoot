package com._daw.proyecto.torneos.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import com._daw.proyecto.torneos.entity.Torneo;
import com._daw.proyecto.torneos.enums.EstadoTorneo;
import com._daw.proyecto.torneos.service.TorneoService;
import com._daw.proyecto.datos.repository.JuegoRepository;

@Controller
@RequestMapping("/torneo")
public class TorneoController {

    @Autowired
    private TorneoService torneoService;

    @Autowired
    private JuegoRepository juegoRepository;

    // Listar y buscar torneos
    @GetMapping("/lista")
    public String listar(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "") String nombre,
            @RequestParam(required = false) EstadoTorneo estado,
            Model model) {

        Page<Torneo> torneos;

        if (!nombre.isEmpty()) {
            torneos = torneoService.buscarPorNombre(
                nombre, PageRequest.of(pagina, 10)
            );
        } else if (estado != null) {
            torneos = torneoService.filtrarPorEstado(
                estado, PageRequest.of(pagina, 10)
            );
        } else {
            torneos = torneoService.listarTorneos(
                PageRequest.of(pagina, 10)
            );
        }

        model.addAttribute("torneos", torneos);
        model.addAttribute("estados", EstadoTorneo.values());
        model.addAttribute("nombre", nombre);
        model.addAttribute("estado", estado);
        model.addAttribute("pagina", pagina);

        return "torneo/lista";
    }

    // Mostrar formulario de creacion
    @GetMapping("/nuevo")
    public String nuevo(Model model) {

        model.addAttribute("torneo", new Torneo());
        model.addAttribute("estados", EstadoTorneo.values());
        model.addAttribute("juegos", juegoRepository.findAll());

        return "torneo/formulario";
    }

    // Mostrar formulario de modificacion
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id,
                         Model model,
                         RedirectAttributes ra) {

        Torneo torneo = torneoService.buscarPorId(id);

        if (torneo == null) {
            ra.addFlashAttribute("error", "El torneo no existe");
            return "redirect:/torneo/lista";
        }

        model.addAttribute("torneo", torneo);
        model.addAttribute("estados", EstadoTorneo.values());
        model.addAttribute("juegos", juegoRepository.findAll());

        return "torneo/formulario";
    }

    // Guardar torneo
    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Torneo torneo,
                          Model model,
                          RedirectAttributes ra) {

        Torneo resultado = null;

        if (torneo.getJuego() != null) {
            resultado = torneoService.guardarTorneo(torneo);
        }

        if (resultado == null) {

            model.addAttribute("torneo", torneo);
            model.addAttribute("estados", EstadoTorneo.values());
            model.addAttribute("juegos", juegoRepository.findAll());
            model.addAttribute("error", "Revisa los datos del torneo");

            return "torneo/formulario";
        }

        ra.addFlashAttribute("mensaje", "Torneo guardado correctamente");

        return "redirect:/torneo/lista";
    }

    // Eliminar torneo
    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id,
                           RedirectAttributes ra) {

        if (torneoService.eliminarTorneo(id)) {
            ra.addFlashAttribute("mensaje", "Torneo eliminado correctamente");
        } else {
            ra.addFlashAttribute("error", "No se puede eliminar el torneo");
        }

        return "redirect:/torneo/lista";
    }

    // Cancelar torneo
    @PostMapping("/cancelar/{id}")
    public String cancelar(@PathVariable Long id,
                           RedirectAttributes ra) {

        if (torneoService.cancelarTorneo(id)) {
            ra.addFlashAttribute("mensaje", "Torneo cancelado correctamente");
        } else {
            ra.addFlashAttribute("error", "No se puede cancelar el torneo");
        }

        return "redirect:/torneo/lista";
    }

    // Cerrar las inscripciones
    @PostMapping("/cerrar/{id}")
    public String cerrar(@PathVariable Long id,
                         RedirectAttributes ra) {

        Torneo torneo = torneoService.buscarPorId(id);

        if (torneo != null &&
            torneo.getEstado() == EstadoTorneo.ABIERTO) {

            torneo.setEstado(EstadoTorneo.CERRADO);

            if (torneoService.guardarTorneo(torneo) != null) {
                ra.addFlashAttribute("mensaje", "Inscripciones cerradas");
            } else {
                ra.addFlashAttribute("error", "No se ha podido cerrar el torneo");
            }

        } else {
            ra.addFlashAttribute("error", "No se pueden cerrar las inscripciones");
        }

        return "redirect:/torneo/lista";
    }
}