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
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EquipoService {

    private final EquipoRepository equipoRepository;
    private final JugadorRepository jugadorRepository;
    private final PartidoRealRepository partidoRepository;

    public Page<Equipo> listar(String texto, int pagina, int tamano) {
        PageRequest pageable = PageRequest.of(pagina, tamano, Sort.by("nombre"));
        return equipoRepository.findByNombreContainingIgnoreCase(texto == null ? "" : texto.trim(), pageable);
    }

    public Equipo obtener(Long id) {
        return equipoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Equipo no encontrado"));
    }

    public List<Jugador> jugadoresDe(Long equipoId) {
        return jugadorRepository.findByEquipoIdOrderByAliasAsc(equipoId);
    }

    public Page<PartidoReal> partidosDe(Long equipoId, int pagina, int tamano) {
        return partidoRepository.findByEquipo1IdOrEquipo2IdOrderByFechaPartidoDesc(
                equipoId, equipoId, PageRequest.of(pagina, tamano));
    }
}