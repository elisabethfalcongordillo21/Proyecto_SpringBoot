package com._daw.proyecto.torneos.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com._daw.proyecto.torneos.entity.Torneo;
import com._daw.proyecto.torneos.enums.EstadoTorneo;
import com._daw.proyecto.torneos.repository.TorneoRepository;
import com._daw.proyecto.torneos.repository.InscripcionRepository;
import com._daw.proyecto.torneos.repository.PartidoTorneoRepository;

@Service
public class TorneoService {

    @Autowired
    private TorneoRepository torneoRepository;

    @Autowired
    private InscripcionRepository inscripcionRepository;

    @Autowired
    private PartidoTorneoRepository partidoRepository;

    // Listar todos los torneos
    public Page<Torneo> listarTorneos(Pageable pageable) {
        return torneoRepository.findAll(pageable);
    }

    // Buscar un torneo por su ID
    public Torneo buscarPorId(Long id) {
        return torneoRepository.findById(id).orElse(null);
    }

    // Buscar torneos por nombre
    public Page<Torneo> buscarPorNombre(String nombre, Pageable pageable) {
        return torneoRepository.findByNombreContainingIgnoreCase(nombre, pageable);
    }

    // Filtrar torneos por estado
    public Page<Torneo> filtrarPorEstado(EstadoTorneo estado, Pageable pageable) {
        return torneoRepository.findByEstado(estado, pageable);
    }

    // Guardar o modificar un torneo
    public Torneo guardarTorneo(Torneo torneo) {

        if (torneo.getNombre() == null || torneo.getNombre().isBlank()) {
            return null;
        }

        if (torneo.getFechaInicio() == null || torneo.getFechaFin() == null) {
            return null;
        }

        if (torneo.getFechaFin().isBefore(torneo.getFechaInicio())) {
            return null;
        }

        if (torneo.getMaxParticipantes() < 2) {
            return null;
        }

        if (torneo.getEstado() == null) {
            torneo.setEstado(EstadoTorneo.ABIERTO);
        }

        return torneoRepository.save(torneo);
    }

    // Eliminar un torneo sin inscripciones ni partidos
    public boolean eliminarTorneo(Long id) {

        Torneo torneo = buscarPorId(id);

        if (torneo == null) {
            return false;
        }

        if (inscripcionRepository.findByTorneo_IdTorneo(
                id, Pageable.unpaged()).hasContent()) {
            return false;
        }

        if (partidoRepository.existsByTorneo_IdTorneo(id)) {
            return false;
        }

        torneoRepository.delete(torneo);
        return true;
    }

    // Cancelar un torneo
    public boolean cancelarTorneo(Long id) {

        Torneo torneo = buscarPorId(id);

        if (torneo == null) {
            return false;
        }

        if (torneo.getEstado() == EstadoTorneo.FINALIZADO) {
            return false;
        }

        torneo.setEstado(EstadoTorneo.CANCELADO);
        torneoRepository.save(torneo);

        return true;
    }

    // Contar torneos por estado
    public long contarPorEstado(EstadoTorneo estado) {
        return torneoRepository.countByEstado(estado);
    }
}