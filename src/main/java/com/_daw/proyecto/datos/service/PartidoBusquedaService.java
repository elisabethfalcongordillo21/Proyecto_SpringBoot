package com._daw.proyecto.datos.service;

import com._daw.proyecto.datos.model.EstadoPartido;
import com._daw.proyecto.datos.model.Juego;
import com._daw.proyecto.datos.model.PartidoReal;
import com._daw.proyecto.datos.repository.JuegoRepository;
import com._daw.proyecto.datos.repository.PartidoRealRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PartidoBusquedaService {

    private final PartidoRealRepository partidoRepository;
    private final JuegoRepository juegoRepository;

    public Page<PartidoReal> buscar(Long juegoId, EstadoPartido estado, String texto,
                                    LocalDate desde, LocalDate hasta, int pagina, int tamano) {
        LocalDateTime desdeDateTime = desde != null ? desde.atStartOfDay() : null;
        LocalDateTime hastaDateTime = hasta != null ? hasta.atTime(LocalTime.MAX) : null;
        PageRequest pageable = PageRequest.of(pagina, tamano,
                Sort.by(Sort.Direction.DESC, "fechaPartido"));

        String textoNormalizado = texto == null || texto.trim().isEmpty()
                ? null : texto.trim();

        return partidoRepository.buscarAvanzado(juegoId, estado, textoNormalizado,
                desdeDateTime, hastaDateTime, pageable);
    }

    public List<Juego> listarJuegos() {
        return juegoRepository.findAll(Sort.by(Sort.Direction.ASC, "nombre"));
    }
}
