package com._daw.proyecto.torneos.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com._daw.proyecto.seguridad.model.Usuario;
import com._daw.proyecto.seguridad.repository.UsuarioRepository;
import com._daw.proyecto.torneos.entity.Inscripcion;
import com._daw.proyecto.torneos.entity.Torneo;
import com._daw.proyecto.torneos.enums.EstadoInscripcion;
import com._daw.proyecto.torneos.enums.EstadoTorneo;
import com._daw.proyecto.torneos.repository.InscripcionRepository;
import com._daw.proyecto.torneos.repository.TorneoRepository;

@Service
public class InscripcionService {

    @Autowired
    private InscripcionRepository inscripcionRepository;

    @Autowired
    private TorneoRepository torneoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    // Listar las inscripciones de un torneo
    public Page<Inscripcion> listarInscripciones(Long idTorneo, Pageable pageable) {
        return inscripcionRepository.findByTorneo_IdTorneo(idTorneo, pageable);
    }

    // Buscar una inscripcion por su ID
    public Inscripcion buscarPorId(Long id) {
        return inscripcionRepository.findById(id).orElse(null);
    }

    // Obtener las inscripciones activas
    public List<Inscripcion> listarActivas(Long idTorneo) {
        return inscripcionRepository.findByTorneo_IdTorneoAndEstado(
            idTorneo, EstadoInscripcion.ACTIVA
        );
    }

    // Contar los participantes inscritos
    public long contarParticipantes(Long idTorneo) {
        return inscripcionRepository.countByTorneo_IdTorneoAndEstado(
            idTorneo, EstadoInscripcion.ACTIVA
        );
    }

    // Inscribir a un usuario
    public boolean inscribirUsuario(Long idTorneo, Long idUsuario) {

        Torneo torneo = torneoRepository.findById(idTorneo).orElse(null);
        Usuario usuario = usuarioRepository.findById(idUsuario).orElse(null);

        // Comprobar que existen
        if (torneo == null || usuario == null) {
            return false;
        }

        // Comprobar que el torneo esta abierto
        if (torneo.getEstado() != EstadoTorneo.ABIERTO) {
            return false;
        }

        // Comprobar que quedan plazas
        if (contarParticipantes(idTorneo) >= torneo.getMaxParticipantes()) {
            return false;
        }

        // Comprobar si el usuario ya estaba inscrito
        Inscripcion inscripcion = inscripcionRepository
            .findByTorneo_IdTorneoAndUsuario_IdUsuario(idTorneo, idUsuario)
            .orElse(null);

        if (inscripcion != null) {

            if (inscripcion.getEstado() == EstadoInscripcion.ACTIVA) {
                return false;
            }

        } else {
            inscripcion = new Inscripcion();
        }

        inscripcion.setTorneo(torneo);
        inscripcion.setUsuario(usuario);
        inscripcion.setFechaInscripcion(LocalDateTime.now());
        inscripcion.setEstado(EstadoInscripcion.ACTIVA);

        inscripcionRepository.save(inscripcion);

        return true;
    }

    // Cancelar una inscripcion
    public boolean cancelarInscripcion(Long id) {

        Inscripcion inscripcion = buscarPorId(id);

        if (inscripcion == null) {
            return false;
        }

        if (inscripcion.getTorneo().getEstado() != EstadoTorneo.ABIERTO) {
            return false;
        }

        if (inscripcion.getEstado() == EstadoInscripcion.CANCELADA) {
            return false;
        }

        inscripcion.setEstado(EstadoInscripcion.CANCELADA);
        inscripcionRepository.save(inscripcion);

        return true;
    }
}