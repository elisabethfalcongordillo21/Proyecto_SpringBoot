package com._daw.proyecto.datos.service;

import com._daw.proyecto.datos.dto.PandaScoreDtos.*;
import com._daw.proyecto.datos.model.Juego;
import com._daw.proyecto.datos.model.Oferta;
import com._daw.proyecto.datos.repository.JuegoRepository;
import com._daw.proyecto.datos.repository.OfertaRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import org.springframework.cache.annotation.CacheEvict;

@Service
public class CheapSharkService {
    private static final int POR_PAGINA = 60;
    private static final ZoneId ZONA = ZoneId.of("Europe/Madrid");

    private final RestClient restClient;
    private final JuegoRepository juegoRepository;
    private final OfertaRepository ofertaRepository;
    private final AvisoOfertaService avisoOfertaService;

    // El User-Agent identifica a la aplicación (lo exige CheapShark).
    // Se puede cambiar con la variable de entorno CHEAPSHARK_USER_AGENT.
    public CheapSharkService(
            @Value("${CHEAPSHARK_USER_AGENT:ProyectoDAW/1.0 (proyecto-daw@example.com)}") String userAgent,
            JuegoRepository juegoRepository,
            OfertaRepository ofertaRepository,
            AvisoOfertaService avisoOfertaService) {
        this.restClient = RestClient.builder()
                .baseUrl("https://www.cheapshark.com/api/1.0")
                .defaultHeader(HttpHeaders.USER_AGENT, userAgent)
                .build();
        this.juegoRepository = juegoRepository;
        this.ofertaRepository = ofertaRepository;
        this.avisoOfertaService = avisoOfertaService;
    }

    /**
     * Importa ofertas actuales. Si la oferta ya existe (mismo dealID) se actualiza.
     */
    @CacheEvict(value = {"tiendas", "juegos", "estadisticas"}, allEntries = true)
    @Transactional
    public OfertasResult importarOfertas(int paginas) {
        Map<String, String> tiendas = cargarTiendas();
        int guardadas = 0, omitidas = 0;

        for (int pagina = 0; pagina < paginas; pagina++) {
            final int p = pagina;
            List<DealDto> respuesta = restClient.get()
                    .uri(uri -> uri.path("/deals")
                            .queryParam("pageSize", POR_PAGINA)
                            .queryParam("pageNumber", p)
                            .queryParam("onSale", 1)
                            .build())
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<DealDto>>() {});

            if (respuesta == null || respuesta.isEmpty()) {
                break;
            }

            for (DealDto d : respuesta) {
                if (d.dealId() == null || d.gameId() == null) {
                    omitidas++;
                    continue;
                }
                Juego juego = obtenerOCrearJuego(d);

                Oferta o = ofertaRepository.findByIdApi(d.dealId()).orElseGet(Oferta::new);
                boolean nueva = o.getId() == null;
                o.setIdApi(d.dealId());
                o.setJuego(juego);
                o.setTienda(tiendas.getOrDefault(d.storeId(), "Tienda " + d.storeId()));
                o.setPrecioOriginal(decimal(d.normalPrice()));
                o.setPrecioOferta(decimal(d.salePrice()));
                o.setDescuento(decimal(d.savings()));
                o.setUrl("https://www.cheapshark.com/redirect?dealID=" + d.dealId());
                o.setFechaActualizacion(fecha(d.lastChange()));
                ofertaRepository.save(o);
                if (nueva) {
                    avisoOfertaService.avisar(o);
                }
                guardadas++;
            }
        }
        return new OfertasResult(guardadas, omitidas);
    }

    private Map<String, String> cargarTiendas() {
        Map<String, String> mapa = new HashMap<>();
        try {
            List<StoreDto> tiendas = restClient.get()
                    .uri("/stores")
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<StoreDto>>() {});
            if (tiendas != null) {
                for (StoreDto t : tiendas) {
                    mapa.put(t.storeId(), t.storeName());
                }
            }
        } catch (Exception e) {
            // Si falla, se usa "Tienda N" como nombre
        }
        return mapa;
    }

    private Juego obtenerOCrearJuego(DealDto d) {
        return juegoRepository.findByIdCheapshark(d.gameId()).orElseGet(() -> {
            // Si ya existe un juego con ese nombre, se reutiliza para que salten sus avisos
            Juego j = juegoRepository.findFirstByNombreIgnoreCaseAndIdCheapsharkIsNull(nombreJuego(d))
                    .orElseGet(() -> {
                        Juego nuevo = new Juego();
                        nuevo.setNombre(nombreJuego(d));
                        return nuevo;
                    });
            j.setIdCheapshark(d.gameId());
            if (j.getImagen() == null) {
                j.setImagen(d.thumb());
            }
            return juegoRepository.save(j);
        });
    }

    private String nombreJuego(DealDto d) {
        if (d.title() != null && !d.title().isBlank()) return d.title().trim();
        if (d.internalName() != null && !d.internalName().isBlank()) return d.internalName().trim();
        return "Juego " + d.gameId();
    }

    private BigDecimal decimal(String valor) {
        if (valor == null || valor.isBlank()) return null;
        return new BigDecimal(valor).setScale(2, RoundingMode.HALF_UP);
    }

    private LocalDateTime fecha(Long epochSegundos) {
        if (epochSegundos == null) return LocalDateTime.now();
        return LocalDateTime.ofInstant(Instant.ofEpochSecond(epochSegundos), ZONA);
    }
}
