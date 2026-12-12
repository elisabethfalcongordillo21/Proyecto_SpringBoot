package com._daw.proyecto.torneos.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com._daw.proyecto.torneos.entity.Torneo;
import com._daw.proyecto.torneos.entity.Inscripcion;
import com._daw.proyecto.torneos.entity.PartidoTorneo;
import com._daw.proyecto.torneos.enums.EstadoTorneo;
import com._daw.proyecto.torneos.enums.EstadoInscripcion;
import com._daw.proyecto.torneos.enums.EstadoPartido;
import com._daw.proyecto.torneos.repository.TorneoRepository;
import com._daw.proyecto.torneos.repository.InscripcionRepository;
import com._daw.proyecto.torneos.repository.PartidoTorneoRepository;

import java.time.LocalDate;
import java.util.List;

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
    @Transactional
    public Torneo guardarTorneo(Torneo torneo) {

        if (torneo == null) {
            return null;
        }

        // Comprobar el nombre
        if (torneo.getNombre() == null || torneo.getNombre().isBlank()) {
            return null;
        }

        if (torneo.getNombre().length() > 255) {
            return null;
        }

        // Comprobar la descripcion
        if (torneo.getDescripcion() != null &&
            torneo.getDescripcion().length() > 1000) {
            return null;
        }

        // Comprobar el videojuego
        if (torneo.getJuego() == null) {
            return null;
        }

        // Comprobar las fechas
        if (torneo.getFechaInicio() == null ||
            torneo.getFechaFin() == null) {
            return null;
        }

        if (torneo.getFechaFin().isBefore(torneo.getFechaInicio())) {
            return null;
        }

        // Comprobar el numero de participantes
        if (torneo.getMaxParticipantes() < 2) {
            return null;
        }

        // Si es un torneo nuevo
        if (torneo.getIdTorneo() == null) {

            torneo.setEstado(EstadoTorneo.ABIERTO);

        } else {

            // Recuperar el torneo original
            Torneo original = buscarPorId(torneo.getIdTorneo());

            if (original == null) {
                return null;
            }

            // Solo se pueden editar torneos abiertos
            if (original.getEstado() != EstadoTorneo.ABIERTO) {
                return null;
            }

            // Comprobar el numero de inscritos activos
            long inscritos = inscripcionRepository
                .countByTorneo_IdTorneoAndEstado(
                    torneo.getIdTorneo(),
                    EstadoInscripcion.ACTIVA
                );

            if (torneo.getMaxParticipantes() < inscritos) {
                return null;
            }

            // No cambiar el videojuego si hay inscritos
            if (inscritos > 0 &&
                !original.getJuego().getId().equals(
                    torneo.getJuego().getId())) {
                return null;
            }

            // Conservar los datos originales
            original.setNombre(torneo.getNombre());
            original.setDescripcion(torneo.getDescripcion());
            original.setJuego(torneo.getJuego());
            original.setFechaInicio(torneo.getFechaInicio());
            original.setFechaFin(torneo.getFechaFin());
            original.setMaxParticipantes(torneo.getMaxParticipantes());

            return torneoRepository.save(original);
        }

        return torneoRepository.save(torneo);
    }

    // Eliminar un torneo sin inscripciones ni partidos
    @Transactional
    public boolean eliminarTorneo(Long id) {

        if (id == null) {
            return false;
        }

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
    @Transactional
    public boolean cancelarTorneo(Long id) {

        if (id == null) {
            return false;
        }

        Torneo torneo = buscarPorId(id);

        if (torneo == null) {
            return false;
        }

        // No cancelar torneos finalizados o ya cancelados
        if (torneo.getEstado() == EstadoTorneo.FINALIZADO ||
            torneo.getEstado() == EstadoTorneo.CANCELADO) {
            return false;
        }

        // Obtener los partidos del torneo
        List<PartidoTorneo> partidos = partidoRepository
            .findByTorneo_IdTorneoOrderByRondaAscPosicionAsc(id);

        // Cancelar los partidos pendientes o en curso
        for (PartidoTorneo partido : partidos) {

            if (partido.getEstado() == EstadoPartido.PENDIENTE ||
                partido.getEstado() == EstadoPartido.EN_CURSO) {

                partido.setEstado(EstadoPartido.CANCELADO);
                partidoRepository.save(partido);
            }
        }

        // Obtener las inscripciones activas
        List<Inscripcion> inscripciones = inscripcionRepository
            .findByTorneo_IdTorneoAndEstado(
                id, EstadoInscripcion.ACTIVA
            );

        // Cancelar las inscripciones activas
        for (Inscripcion inscripcion : inscripciones) {

            inscripcion.setEstado(EstadoInscripcion.CANCELADA);
            inscripcionRepository.save(inscripcion);
        }

        // Cancelar el torneo
        torneo.setEstado(EstadoTorneo.CANCELADO);
        torneoRepository.save(torneo);

        return true;
    }

    // Cerrar las inscripciones de un torneo
    @Transactional
    public boolean cerrarTorneo(Long id) {

        if (id == null) {
            return false;
        }

        Torneo torneo = buscarPorId(id);

        if (torneo == null) {
            return false;
        }

        if (torneo.getEstado() != EstadoTorneo.ABIERTO) {
            return false;
        }

        long inscritos = inscripcionRepository
            .countByTorneo_IdTorneoAndEstado(
                id, EstadoInscripcion.ACTIVA
            );

        // Comprobar el numero de participantes
        if (inscritos < 2 ||
            inscritos > torneo.getMaxParticipantes()) {
            return false;
        }

        // Comprobar que se pueden generar las eliminatorias
        long cantidad = inscritos;

        while (cantidad > 1 && cantidad % 2 == 0) {
            cantidad = cantidad / 2;
        }

        if (cantidad != 1) {
            return false;
        }

        torneo.setEstado(EstadoTorneo.CERRADO);
        torneoRepository.save(torneo);

        return true;
    }

    // Contar torneos por estado
    public long contarPorEstado(EstadoTorneo estado) {
        return torneoRepository.countByEstado(estado);
    }

    // Obtener los torneos filtrados para generar el PDF
    public List<Torneo> obtenerTorneosPdf(
            Long idJuego, LocalDate desde, LocalDate hasta) {

        if (desde == null) {
            desde = LocalDate.of(1900, 1, 1);
        }

        if (hasta == null) {
            hasta = LocalDate.of(9999, 12, 31);
        }

        if (idJuego != null) {

            return torneoRepository.findByJuego_IdAndFechaInicioBetween(
                idJuego, desde, hasta
            );

        } else {

            return torneoRepository.findByFechaInicioBetween(
                desde, hasta
            );
        }
    }
}