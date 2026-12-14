package com._daw.proyecto.torneos.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.WebDataBinder;

import jakarta.servlet.http.HttpServletRequest;

import com._daw.proyecto.torneos.entity.Torneo;
import com._daw.proyecto.torneos.enums.EstadoTorneo;
import com._daw.proyecto.torneos.service.TorneoService;
import com._daw.proyecto.torneos.service.PdfService;
import com._daw.proyecto.datos.repository.JuegoRepository;
import com._daw.proyecto.seguridad.model.Usuario;
import com._daw.proyecto.seguridad.repository.UsuarioRepository;
import com._daw.proyecto.seguridad.service.UsuarioAutenticado;

@Controller
@RequestMapping("/torneo")
public class TorneoController {

    @Autowired
    private TorneoService torneoService;

    @Autowired
    private JuegoRepository juegoRepository;

    @Autowired
    private PdfService pdfService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    // Campos permitidos en el formulario
    @InitBinder("torneo")
    public void configurarFormulario(WebDataBinder binder) {
        binder.setAllowedFields(
            "idTorneo", "nombre", "descripcion", "juego",
            "fechaInicio", "fechaFin", "maxParticipantes"
        );
    }

    // Listar y buscar torneos
    @GetMapping("/lista")
    public String listar(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "") String nombre,
            @RequestParam(required = false) EstadoTorneo estado,
            HttpServletRequest peticion,
            Model model) {

        if (pagina < 0) {
            pagina = 0;
        }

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
        model.addAttribute("juegos", juegoRepository.findAll());

        // Permisos del usuario
        model.addAttribute("esAdmin", peticion.isUserInRole("ADMIN"));
        model.addAttribute("esUsuario", peticion.isUserInRole("USUARIO"));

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
    public String guardar(
            @ModelAttribute Torneo torneo,
            @AuthenticationPrincipal UsuarioAutenticado actual,
            Model model,
            RedirectAttributes ra) {

        if (actual == null) {
            return "redirect:/login";
        }

        // Asignar el organizador al crear un torneo
        if (torneo.getIdTorneo() == null) {

            Usuario organizador = usuarioRepository
                .findById(actual.getIdUsuario())
                .orElse(null);

            if (organizador == null) {
                ra.addFlashAttribute(
                    "error", "No se encuentra el organizador"
                );
                return "redirect:/torneo/lista";
            }

            torneo.setOrganizador(organizador);
        }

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

        ra.addFlashAttribute(
            "mensaje", "Torneo guardado correctamente"
        );

        return "redirect:/torneo/lista";
    }

    // Eliminar torneo
    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id,
                           RedirectAttributes ra) {

        if (torneoService.eliminarTorneo(id)) {
            ra.addFlashAttribute(
                "mensaje", "Torneo eliminado correctamente"
            );
        } else {
            ra.addFlashAttribute(
                "error", "No se puede eliminar el torneo"
            );
        }

        return "redirect:/torneo/lista";
    }

    // Cancelar torneo
    @PostMapping("/cancelar/{id}")
    public String cancelar(@PathVariable Long id,
                           RedirectAttributes ra) {

        if (torneoService.cancelarTorneo(id)) {
            ra.addFlashAttribute(
                "mensaje", "Torneo cancelado correctamente"
            );
        } else {
            ra.addFlashAttribute(
                "error", "No se puede cancelar el torneo"
            );
        }

        return "redirect:/torneo/lista";
    }

    // Cerrar las inscripciones
    @PostMapping("/cerrar/{id}")
    public String cerrar(@PathVariable Long id,
                         RedirectAttributes ra) {

        if (torneoService.cerrarTorneo(id)) {

            ra.addFlashAttribute(
                "mensaje", "Inscripciones cerradas"
            );

        } else {

            ra.addFlashAttribute("error",
                "No se pueden cerrar las inscripciones. "
                + "Comprueba el estado y el número de participantes.");

        }

        return "redirect:/torneo/lista";
    }

    // Descargar PDF de torneos con filtros
    @GetMapping("/pdf")
    public ResponseEntity<byte[]> descargarPdf(

            @RequestParam(required = false) Long idJuego,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate desde,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate hasta) {

        if (desde != null && hasta != null && hasta.isBefore(desde)) {
            return ResponseEntity.badRequest().build();
        }

        List<Torneo> torneos = torneoService.obtenerTorneosPdf(
            idJuego, desde, hasta
        );

        byte[] pdf = pdfService.generarPdfTorneos(torneos);

        if (pdf == null) {
            return ResponseEntity.internalServerError().build();
        }

        return ResponseEntity.ok()
            .header(
                HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=torneos.pdf"
            )
            .contentType(MediaType.APPLICATION_PDF)
            .body(pdf);
    }

    // Mostrar estadisticas de los torneos
    @GetMapping("/estadisticas")
    public String estadisticas(Model model) {

        model.addAttribute("abiertos",
            torneoService.contarPorEstado(EstadoTorneo.ABIERTO));

        model.addAttribute("cerrados",
            torneoService.contarPorEstado(EstadoTorneo.CERRADO));

        model.addAttribute("enCurso",
            torneoService.contarPorEstado(EstadoTorneo.EN_CURSO));

        model.addAttribute("finalizados",
            torneoService.contarPorEstado(EstadoTorneo.FINALIZADO));

        model.addAttribute("cancelados",
            torneoService.contarPorEstado(EstadoTorneo.CANCELADO));

        return "torneo/estadisticas";
    }
}