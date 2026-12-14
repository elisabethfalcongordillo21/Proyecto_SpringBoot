package com._daw.proyecto.datos.service;

import com._daw.proyecto.datos.exception.NotFoundException;
import com._daw.proyecto.datos.model.Equipo;
import com._daw.proyecto.datos.model.Jugador;
import com._daw.proyecto.datos.model.PartidoReal;
import com._daw.proyecto.datos.repository.EquipoRepository;
import com._daw.proyecto.datos.repository.JugadorRepository;
import com._daw.proyecto.datos.repository.PartidoRealRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com._daw.proyecto.datos.dto.EquiposPorJuegoDTO;
import org.springframework.cache.annotation.Cacheable;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EquipoService {
    private final EquipoRepository equipoRepository;
    private final JugadorRepository jugadorRepository;
    private final PartidoRealRepository partidoRepository;

    public Page<Equipo> listar(String texto, Pageable pageable) {
        return equipoRepository.findByNombreContainingIgnoreCase(texto == null ? "" : texto.trim(), pageable);
    }

    public Equipo obtener(Long id) {
        return equipoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Equipo no encontrado"));
    }

    public Jugador obtenerJugador(Long id) {
        Optional<Jugador> jugador = jugadorRepository.findConEquipoById(id);

        if (jugador.isEmpty()) {
            throw new NotFoundException("Jugador no encontrado");
        }

        return jugador.get();
    }

    public Page<Jugador> jugadoresDe(Long equipoId, Pageable pageable) {
        return jugadorRepository.findByEquipoId(equipoId, pageable);
    }

    public Page<PartidoReal> partidosDe(Long equipoId, Pageable pageable) {
        return partidoRepository.findByEquipo1IdOrEquipo2IdOrderByFechaPartidoDesc(
                equipoId, equipoId, pageable);
    }

    @Cacheable("estadisticas")
    public List<EquiposPorJuegoDTO> equiposPorJuego() {
        return equipoRepository.contarPorJuego();
    }
}
