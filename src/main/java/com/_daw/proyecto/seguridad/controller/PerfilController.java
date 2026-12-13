package com._daw.proyecto.seguridad.controller;

import java.nio.file.Path;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com._daw.proyecto.seguridad.model.Usuario;
import com._daw.proyecto.seguridad.service.FotoService;
import com._daw.proyecto.seguridad.service.PerfilService;
import com._daw.proyecto.seguridad.service.UsuarioAutenticado;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/** Panel personal. Siempre trabaja con el usuario de la sesión, nunca con un id de la petición. */
@Controller
@RequiredArgsConstructor
public class PerfilController {

    private final PerfilService perfilService;
    private final FotoService fotoService;

    @GetMapping("/perfil")
    public String perfil(@AuthenticationPrincipal UsuarioAutenticado actual,
            @RequestParam(defaultValue = "0") int page, Model model) {
        Usuario usuario = perfilService.usuario(actual.getIdUsuario());
        PerfilForm form = new PerfilForm();
        form.setNombre(usuario.getNombre());
        form.setApellidos(usuario.getApellidos());
        model.addAttribute("perfilForm", form);
        return vista(actual, page, model);
    }

    @PostMapping("/perfil")
    public String guardar(@AuthenticationPrincipal UsuarioAutenticado actual,
            @Valid @ModelAttribute PerfilForm perfilForm, BindingResult errores,
            @RequestParam(required = false) MultipartFile foto, Model model) {
        if (errores.hasErrors()) {
            return vista(actual, 0, model);
        }
        String nueva = null;
        if (foto != null && !foto.isEmpty()) {
            nueva = fotoService.guardar(foto);
            if (nueva == null) {
                model.addAttribute("errorFoto", "El archivo no es una imagen válida (JPG, PNG o GIF)");
                return vista(actual, 0, model);
            }
        }
        String anterior = perfilService.usuario(actual.getIdUsuario()).getFoto();
        perfilService.actualizar(actual.getIdUsuario(), perfilForm.getNombre(), perfilForm.getApellidos(), nueva);
        if (nueva != null) {
            fotoService.borrar(anterior);
        }
        actual.setNombre(perfilForm.getNombre().trim()); // para la barra de navegación
        return "redirect:/perfil?guardado";
    }

    @GetMapping("/fotos/{nombre}")
    public ResponseEntity<Resource> foto(@PathVariable String nombre) {
        Path ruta = fotoService.ruta(nombre);
        if (ruta == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(new FileSystemResource(ruta));
    }

    private String vista(UsuarioAutenticado actual, int page, Model model) {
        model.addAttribute("usuario", perfilService.usuario(actual.getIdUsuario()));
        model.addAttribute("actividad", perfilService.actividad(actual.getIdUsuario(),
                PageRequest.of(Math.max(page, 0), 10, Sort.by(Sort.Direction.DESC, "fechaHora"))));
        model.addAttribute("urlPagina", "/perfil");
        return "perfil/index";
    }
}
