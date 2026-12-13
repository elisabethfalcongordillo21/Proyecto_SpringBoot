package com._daw.proyecto.datos.service;

import com._daw.proyecto.datos.model.Oferta;
import com._daw.proyecto.datos.model.Wishlist;
import com._daw.proyecto.datos.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AvisoOfertaService {

    private final WishlistRepository wishlistRepository;
    private final EnvioCorreo envioCorreo;

    public void avisar(Oferta oferta) {
        List<Wishlist> interesados = wishlistRepository
                .findByJuegoIdAndNotificarOfertasTrue(
                        oferta.getJuego().getId()
                );

        String juego = oferta.getJuego().getNombre();

        for (Wishlist wishlist : interesados) {
            envioCorreo.enviarCorreo(
                    wishlist.getUsuario().getEmail(),
                    "Oferta de " + juego,
                    "<p>"
                            + HtmlUtils.htmlEscape(juego)
                            + " está a "
                            + oferta.getPrecioOferta()
                            + " $ en "
                            + HtmlUtils.htmlEscape(oferta.getTienda())
                            + "</p><a href=\"" + oferta.getUrl() + "\">Ver oferta</a>"
            );
        }
    }
}
