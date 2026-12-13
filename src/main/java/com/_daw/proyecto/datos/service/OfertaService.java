package com._daw.proyecto.datos.service;

import com._daw.proyecto.datos.model.Oferta;
import com._daw.proyecto.datos.repository.OfertaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.cache.annotation.Cacheable;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OfertaService {

    private static final int TAMANO_PAGINA = 12;

    private final OfertaRepository ofertaRepository;

    public Page<Oferta> buscar(String texto, String tienda, BigDecimal precioMax,
                               BigDecimal descuentoMin, String orden, int pagina) {
        Pageable pageable = PageRequest.of(Math.max(pagina, 0), TAMANO_PAGINA, ordenar(orden));
        return ofertaRepository.buscarAvanzado(vacioANull(texto), vacioANull(tienda),
                precioMax, descuentoMin, pageable);
    }

    @Cacheable("tiendas")
    public List<String> listarTiendas() {
        return ofertaRepository.listarTiendas();
    }

    // Solo se aceptan órdenes conocidas: así nadie rompe la consulta cambiando la URL
    private Sort ordenar(String orden) {
        Sort sort = switch (orden == null ? "" : orden) {
            case "precio_asc" -> Sort.by("precioOferta").ascending();
            case "precio_desc" -> Sort.by("precioOferta").descending();
            case "descuento" -> Sort.by("descuento").descending();
            case "nombre" -> Sort.by("juego.nombre").ascending();
            default -> Sort.by("fechaActualizacion").descending();
        };
        return sort.and(Sort.by("id")); // desempate para que la paginación sea estable
    }

    private String vacioANull(String valor) {
        return valor == null || valor.trim().isEmpty() ? null : valor.trim();
    }
}