package com._daw.proyecto.datos.controller;

import com._daw.proyecto.datos.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/wishlist")
@RequiredArgsConstructor
public class WishlistController {

    private final WishlistService wishlistService;

    @GetMapping
    public String listar(@RequestParam(defaultValue = "0") int pagina, Model model) {
        model.addAttribute("pagina", wishlistService.listar(pagina, 12));
        model.addAttribute("juegos", wishlistService.listarTodosLosJuegos());
        return "datos/wishlist/lista";
    }

    @PostMapping("/agregar")
    public String agregar(@RequestParam Long juegoId,
                          @RequestParam(defaultValue = "false") boolean notificarOfertas,
                          RedirectAttributes redirectAttributes) {
        wishlistService.agregar(juegoId, notificarOfertas);
        redirectAttributes.addFlashAttribute("mensaje", "Juego añadido a tu wishlist.");
        return "redirect:/wishlist";
    }

    @PostMapping("/{id}/notificaciones")
    public String cambiarNotificaciones(@PathVariable Long id,
                                        @RequestParam(defaultValue = "false") boolean notificarOfertas,
                                        RedirectAttributes redirectAttributes) {
        wishlistService.cambiarNotificaciones(id, notificarOfertas);
        redirectAttributes.addFlashAttribute("mensaje", "Preferencias de notificaciones actualizadas.");
        return "redirect:/wishlist";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id,
                           RedirectAttributes redirectAttributes) {
        wishlistService.eliminar(id);
        redirectAttributes.addFlashAttribute("mensaje", "Juego eliminado de tu wishlist.");
        return "redirect:/wishlist";
    }
}
