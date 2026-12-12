package com._daw.proyecto.torneos.service;

import java.util.List;
import java.time.LocalDateTime;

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

@Service
public class PartidoTorneoService {

    @Autowired
    private PartidoTorneoRepository partidoRepository;

    @Autowired
    private TorneoRepository torneoRepository;

    @Autowired
    private InscripcionRepository inscripcionRepository;

    // Listar los partidos de un torneo
    public Page<PartidoTorneo> listarPartidos(
            Long idTorneo, Pageable pageable) {

        return partidoRepository.findByTorneo_IdTorneo(
            idTorneo, pageable
        );
    }

    // Buscar un partido por su ID
    public PartidoTorneo buscarPorId(Long id) {
        return partidoRepository.findById(id).orElse(null);
    }

    // Obtener los partidos ordenados por ronda
    public List<PartidoTorneo> obtenerCuadro(Long idTorneo) {
        return partidoRepository
            .findByTorneo_IdTorneoOrderByRondaAscPosicionAsc(idTorneo);
    }

    // Generar los enfrentamientos
    @Transactional
    public boolean generarPartidos(Long idTorneo) {

        if (idTorneo == null) {
            return false;
        }

        Torneo torneo = torneoRepository.findById(idTorneo).orElse(null);

        if (torneo == null) {
            return false;
        }

        if (torneo.getEstado() != EstadoTorneo.CERRADO) {
            return false;
        }

        // Evitar generar los partidos dos veces
        if (partidoRepository.existsByTorneo_IdTorneo(idTorneo)) {
            return false;
        }

        List<Inscripcion> participantes = inscripcionRepository
            .findByTorneo_IdTorneoAndEstado(
                idTorneo, EstadoInscripcion.ACTIVA
            );

        int cantidad = participantes.size();

        // Comprobar el numero de participantes
        if (cantidad < 2 ||
            cantidad > torneo.getMaxParticipantes()) {
            return false;
        }

        // Comprobar que la cantidad permite eliminacion directa
        int numero = cantidad;

        while (numero > 1) {

            if (numero % 2 != 0) {
                return false;
            }

            numero = numero / 2;
        }

        // Crear los partidos de la primera ronda
        int posicion = 1;

        for (int i = 0; i < cantidad; i = i + 2) {

            PartidoTorneo partido = new PartidoTorneo();

            partido.setTorneo(torneo);
            partido.setRonda(1);
            partido.setPosicion(posicion);
            partido.setParticipante1(participantes.get(i));
            partido.setParticipante2(participantes.get(i + 1));
            partido.setEstado(EstadoPartido.PENDIENTE);

            partidoRepository.save(partido);

            posicion++;
        }

        // Crear los partidos de las siguientes rondas
        int ronda = 2;
        int cantidadPartidos = cantidad / 4;

        while (cantidadPartidos >= 1) {

            for (int i = 1; i <= cantidadPartidos; i++) {

                PartidoTorneo partido = new PartidoTorneo();

                partido.setTorneo(torneo);
                partido.setRonda(ronda);
                partido.setPosicion(i);
                partido.setEstado(EstadoPartido.PENDIENTE);

                partidoRepository.save(partido);
            }

            ronda++;
            cantidadPartidos = cantidadPartidos / 2;
        }

        // Cambiar el estado del torneo
        torneo.setEstado(EstadoTorneo.EN_CURSO);
        torneoRepository.save(torneo);

        return true;
    }

    // Registrar el resultado de un partido
    @Transactional
    public boolean guardarResultado(Long id, int puntos1, int puntos2) {

        if (id == null) {
            return false;
        }

        PartidoTorneo partido = buscarPorId(id);

        if (partido == null) {
            return false;
        }

        // Comprobar el estado del torneo
        if (partido.getTorneo().getEstado() != EstadoTorneo.EN_CURSO) {
            return false;
        }

        // Comprobar el estado del partido
        if (partido.getEstado() == EstadoPartido.FINALIZADO ||
            partido.getEstado() == EstadoPartido.CANCELADO) {
            return false;
        }

        // Comprobar que existen los participantes
        if (partido.getParticipante1() == null ||
            partido.getParticipante2() == null) {
            return false;
        }

        // Comprobar que los participantes son diferentes
        if (partido.getParticipante1().getIdInscripcion().equals(
            partido.getParticipante2().getIdInscripcion())) {
            return false;
        }

        // Comprobar que las inscripciones estan activas
        if (partido.getParticipante1().getEstado() != EstadoInscripcion.ACTIVA ||
            partido.getParticipante2().getEstado() != EstadoInscripcion.ACTIVA) {
            return false;
        }

        // No permitir puntuaciones negativas
        if (puntos1 < 0 || puntos2 < 0) {
            return false;
        }

        // No permitir empates
        if (puntos1 == puntos2) {
            return false;
        }

        partido.setPuntuacion1(puntos1);
        partido.setPuntuacion2(puntos2);

        // Registrar la fecha si no tiene una asignada
        if (partido.getFechaPartido() == null) {
            partido.setFechaPartido(LocalDateTime.now());
        }

        // Determinar el ganador
        if (puntos1 > puntos2) {
            partido.setGanador(partido.getParticipante1());
        } else {
            partido.setGanador(partido.getParticipante2());
        }

        partido.setEstado(EstadoPartido.FINALIZADO);
        partidoRepository.save(partido);

        // Pasar al ganador a la siguiente ronda
        avanzarGanador(partido);

        return true;
    }

    // Avanzar al ganador a la siguiente ronda
    private void avanzarGanador(PartidoTorneo partido) {

        Long idTorneo = partido.getTorneo().getIdTorneo();

        int siguienteRonda = partido.getRonda() + 1;
        int siguientePosicion = (partido.getPosicion() + 1) / 2;

        PartidoTorneo siguientePartido = partidoRepository
            .findByTorneo_IdTorneoAndRondaAndPosicion(
                idTorneo, siguienteRonda, siguientePosicion
            ).orElse(null);

        // Si no hay siguiente partido, era la final
        if (siguientePartido == null) {

            Torneo torneo = partido.getTorneo();

            torneo.setEstado(EstadoTorneo.FINALIZADO);
            torneoRepository.save(torneo);

        } else {

            if (partido.getPosicion() % 2 != 0) {

                siguientePartido.setParticipante1(partido.getGanador());

            } else {

                siguientePartido.setParticipante2(partido.getGanador());

            }

            partidoRepository.save(siguientePartido);
        }
    }
}