package com._daw.proyecto.seguridad.config;

import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import com._daw.proyecto.seguridad.model.Usuario;
import com._daw.proyecto.seguridad.repository.UsuarioRepository;
import com._daw.proyecto.seguridad.service.UsuarioAutenticado;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

/** Cierra la sesión de un usuario que el administrador ha desactivado mientras la tenía abierta. */
@RequiredArgsConstructor
class CuentaActivaFilter extends OncePerRequestFilter {

    private final UsuarioRepository usuarioRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest peticion, HttpServletResponse respuesta,
            FilterChain cadena) throws ServletException, IOException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UsuarioAutenticado actual
                && !usuarioRepository.findById(actual.getIdUsuario()).map(Usuario::getActivo).orElse(false)) {
            SecurityContextHolder.clearContext();
            HttpSession sesion = peticion.getSession(false);
            if (sesion != null) {
                sesion.invalidate();
            }
            respuesta.sendRedirect(peticion.getContextPath() + "/login?error");
            return;
        }
        cadena.doFilter(peticion, respuesta);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest peticion) {
        String ruta = peticion.getServletPath();
        return ruta.startsWith("/css/") || ruta.startsWith("/js/") || ruta.startsWith("/img/");
    }
}
