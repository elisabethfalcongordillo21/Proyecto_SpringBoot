package com._daw.proyecto.datos.service;

import com._daw.proyecto.datos.exception.NotFoundException;
import com._daw.proyecto.datos.model.Juego;
import com._daw.proyecto.datos.model.Wishlist;
import com._daw.proyecto.datos.repository.JuegoRepository;
import com._daw.proyecto.datos.repository.WishlistRepository;
import com._daw.proyecto.seguridad.model.Usuario;
import com._daw.proyecto.seguridad.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WishlistService {

    private static final String USUARIO_DEV = "usuario@proyecto.com";

    private final WishlistRepository wishlistRepository;
    private final UsuarioRepository usuarioRepository;
    private final JuegoRepository juegoRepository;

    public Page<Wishlist> listar(int pagina, int tamano) {
        Usuario usuario = obtenerUsuarioDev();
        PageRequest pageable = PageRequest.of(pagina, tamano,
                Sort.by(Sort.Direction.DESC, "fechaCreacion"));
        return wishlistRepository.findByUsuarioIdUsuario(usuario.getIdUsuario(), pageable);
    }

    public List<Juego> listarTodosLosJuegos() {
        return juegoRepository.findAll(Sort.by(Sort.Direction.ASC, "nombre"));
    }

    @Transactional
    public void agregar(Long juegoId, boolean notificarOfertas) {
        Usuario usuario = obtenerUsuarioDev();
        Juego juego = juegoRepository.findById(juegoId)
                .orElseThrow(() -> new NotFoundException("Juego no encontrado"));

        if (wishlistRepository.findByUsuarioIdUsuarioAndJuegoId(
                usuario.getIdUsuario(), juegoId).isPresent()) {
            return;
        }

        Wishlist wishlist = new Wishlist();
        wishlist.setUsuario(usuario);
        wishlist.setJuego(juego);
        wishlist.setNotificarOfertas(notificarOfertas);
        wishlistRepository.save(wishlist);
    }

    @Transactional
    public void cambiarNotificaciones(Long wishlistId, boolean notificarOfertas) {
        Usuario usuario = obtenerUsuarioDev();
        Wishlist wishlist = wishlistRepository.findById(wishlistId)
                .orElseThrow(() -> new NotFoundException("Elemento de wishlist no encontrado"));

        comprobarPropietario(wishlist, usuario);
        wishlist.setNotificarOfertas(notificarOfertas);
    }

    @Transactional
    public void eliminar(Long wishlistId) {
        Usuario usuario = obtenerUsuarioDev();
        Wishlist wishlist = wishlistRepository.findById(wishlistId)
                .orElseThrow(() -> new NotFoundException("Elemento de wishlist no encontrado"));

        comprobarPropietario(wishlist, usuario);
        wishlistRepository.delete(wishlist);
    }

    private Usuario obtenerUsuarioDev() {
        return usuarioRepository.findByEmail(USUARIO_DEV)
                .orElseThrow(() -> new NotFoundException("Usuario de desarrollo no encontrado"));
    }

    private void comprobarPropietario(Wishlist wishlist, Usuario usuario) {
        if (!wishlist.getUsuario().getIdUsuario().equals(usuario.getIdUsuario())) {
            throw new NotFoundException("Elemento de wishlist no encontrado");
        }
    }
}
