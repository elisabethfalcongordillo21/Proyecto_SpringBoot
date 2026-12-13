package com._daw.proyecto.datos.service;

import com._daw.proyecto.datos.dto.PandaScoreDtos.*;
import com._daw.proyecto.datos.model.Equipo;
import com._daw.proyecto.datos.model.EstadoPartido;
import com._daw.proyecto.datos.model.Juego;
import com._daw.proyecto.datos.model.PartidoReal;
import com._daw.proyecto.datos.repository.EquipoRepository;
import com._daw.proyecto.datos.repository.JuegoRepository;
import com._daw.proyecto.datos.repository.PartidoRealRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;
import org.springframework.cache.annotation.CacheEvict;

@Service
public class PandaScorePartidosService {

    private static final int POR_PAGINA = 50;
    private static final ZoneId ZONA = ZoneId.of("Europe/Madrid");
    private static final Set<String> TIPOS = Set.of("past", "upcoming", "running");

    private final RestClient restClient;
    private final String token;
    private final JuegoRepository juegoRepository;
    private final EquipoRepository equipoRepository;
    private final PartidoRealRepository partidoRepository;

    public PandaScorePartidosService(@Value("${PANDASCORE_TOKEN:}") String token,
                                     JuegoRepository juegoRepository,
                                     EquipoRepository equipoRepository,
                                     PartidoRealRepository partidoRepository) {
        this.token = token;
        this.restClient = RestClient.builder()
                .baseUrl("https://api.pandascore.co")
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .build();
        this.juegoRepository = juegoRepository;
        this.equipoRepository = equipoRepository;
        this.partidoRepository = partidoRepository;
    }

    /**
     * Importa partidos de un videojuego.
     * Si el partido ya existe (mismo id_api) se actualiza, no se duplica.
     */
    @CacheEvict(value = {"tiendas", "juegos", "estadisticas"}, allEntries = true)
    @Transactional
    public PartidosResult importarPartidos(String videojuego, String tipo, int paginas) {
        if (token == null || token.isBlank()) {
            throw new IllegalStateException("Falta la variable de entorno PANDASCORE_TOKEN");
        }
        if (!TIPOS.contains(tipo)) {
            throw new IllegalArgumentException("tipo debe ser past, upcoming o running");
        }

        int guardados = 0, omitidos = 0;

        for (int pagina = 1; pagina <= paginas; pagina++) {
            final int p = pagina;
            List<MatchDto> respuesta = restClient.get()
                    .uri(uri -> uri.path("/{juego}/matches/{tipo}")
                            .queryParam("per_page", POR_PAGINA)
                            .queryParam("page", p)
                            .build(videojuego, tipo))
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<MatchDto>>() {});

            if (respuesta == null || respuesta.isEmpty()) {
                break;
            }

            for (MatchDto m : respuesta) {
                if (!esValido(m)) {
                    omitidos++;
                    continue;
                }
                Juego juego = obtenerOCrearJuego(m.videogame());
                Equipo e1 = obtenerOCrearEquipo(m.opponents().get(0).opponent(), juego);
                Equipo e2 = obtenerOCrearEquipo(m.opponents().get(1).opponent(), juego);

                PartidoReal partido = partidoRepository.findByIdApi(m.id()).orElseGet(PartidoReal::new);
                partido.setIdApi(m.id());
                partido.setJuego(juego);
                partido.setEquipo1(e1);
                partido.setEquipo2(e2);
                partido.setEstado(EstadoPartido.desdeApi(m.status()));
                partido.setFechaPartido(fecha(m.scheduledAt() != null ? m.scheduledAt() : m.beginAt()));
                partido.setPuntuacion1(puntuacion(m.results(), e1.getIdApi()));
                partido.setPuntuacion2(puntuacion(m.results(), e2.getIdApi()));
                partido.setGanador(ganador(m.winnerId(), e1, e2));
                partidoRepository.save(partido);
                guardados++;
            }
        }
        return new PartidosResult(guardados, omitidos);
    }

    // Un partido sin dos rivales definidos no se puede guardar
    private boolean esValido(MatchDto m) {
        return m.id() != null
                && m.videogame() != null && m.videogame().id() != null
                && m.opponents() != null && m.opponents().size() >= 2
                && m.opponents().get(0).opponent() != null
                && m.opponents().get(1).opponent() != null
                && m.opponents().get(0).opponent().id() != null
                && m.opponents().get(1).opponent().id() != null;
    }

    private Juego obtenerOCrearJuego(VideogameDto v) {
        return juegoRepository.findByIdPandascore(v.id()).orElseGet(() -> {
            Juego j = new Juego();
            j.setIdPandascore(v.id());
            j.setNombre(v.name());
            return juegoRepository.save(j);
        });
    }

    // Si el equipo no se había importado antes, se crea con los datos que trae el partido
    private Equipo obtenerOCrearEquipo(TeamDto dto, Juego juego) {
        return equipoRepository.findByIdApi(dto.id()).orElseGet(() -> {
            Equipo e = new Equipo();
            e.setIdApi(dto.id());
            e.setJuego(juego);
            e.setNombre(dto.name() == null ? "Sin nombre" : dto.name().trim());
            e.setSiglas(dto.acronym());
            e.setPais(dto.location());
            e.setImagen(dto.imageUrl());
            return equipoRepository.save(e);
        });
    }

    private Integer puntuacion(List<ResultDto> results, Long teamId) {
        if (results == null || teamId == null) return null;
        return results.stream()
                .filter(r -> teamId.equals(r.teamId()))
                .map(ResultDto::score)
                .findFirst()
                .orElse(null);
    }

    private Equipo ganador(Long winnerId, Equipo e1, Equipo e2) {
        if (winnerId == null) return null;
        if (winnerId.equals(e1.getIdApi())) return e1;
        if (winnerId.equals(e2.getIdApi())) return e2;
        return null;
    }

    private LocalDateTime fecha(String iso) {
        if (iso == null || iso.isBlank()) return null;
        return LocalDateTime.ofInstant(Instant.parse(iso), ZONA);
    }
}