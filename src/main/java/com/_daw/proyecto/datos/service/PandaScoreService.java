package com._daw.proyecto.datos.service;

import com._daw.proyecto.datos.dto.PandaScoreDtos.*;
import com._daw.proyecto.datos.model.Equipo;
import com._daw.proyecto.datos.model.Juego;
import com._daw.proyecto.datos.model.Jugador;
import com._daw.proyecto.datos.repository.EquipoRepository;
import com._daw.proyecto.datos.repository.JuegoRepository;
import com._daw.proyecto.datos.repository.JugadorRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.util.List;
import org.springframework.cache.annotation.CacheEvict;

@Service
public class PandaScoreService {

    private static final int POR_PAGINA = 50;

    private final RestClient restClient;
    private final String token;
    private final JuegoRepository juegoRepository;
    private final EquipoRepository equipoRepository;
    private final JugadorRepository jugadorRepository;

public PandaScoreService(@Value("${PANDASCORE_TOKEN:}") String token,
                         JuegoRepository juegoRepository,
                         EquipoRepository equipoRepository,
                         JugadorRepository jugadorRepository) {
    this.token = token;
    this.restClient = RestClient.builder()
            .baseUrl("https://api.pandascore.co")
            .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token)
            .build();
    this.juegoRepository = juegoRepository;
    this.equipoRepository = equipoRepository;
    this.jugadorRepository = jugadorRepository;
}

    /**
     * Importa equipos (con sus jugadores) de un videojuego, por ejemplo "lol".
     * Si el equipo o jugador ya existe (mismo id_api), lo actualiza en vez de duplicarlo.
     */
    @CacheEvict(value = {"tiendas", "juegos", "estadisticas"}, allEntries = true)
    @Transactional
    public ImportResult importarEquipos(String videojuego, int paginas) {
        if (token == null || token.isBlank()) {
            throw new IllegalStateException("Falta la variable de entorno PANDASCORE_TOKEN");
        }

        int equipos = 0, jugadores = 0, omitidos = 0;

        for (int pagina = 1; pagina <= paginas; pagina++) {
            final int p = pagina;
            List<TeamDto> respuesta = restClient.get()
                    .uri(uri -> uri.path("/{juego}/teams")
                            .queryParam("per_page", POR_PAGINA)
                            .queryParam("page", p)
                            .build(videojuego))
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<TeamDto>>() {});

            if (respuesta == null || respuesta.isEmpty()) {
                break; // no hay más páginas
            }

            for (TeamDto dto : respuesta) {
                if (dto.currentVideogame() == null || dto.currentVideogame().id() == null) {
                    omitidos++;
                    continue;
                }
                Juego juego = obtenerOCrearJuego(dto.currentVideogame());
                Equipo equipo = guardarEquipo(dto, juego);
                equipos++;

                if (dto.players() != null) {
                    for (PlayerDto pj : dto.players()) {
                        guardarJugador(pj, equipo);
                        jugadores++;
                    }
                }
            }
        }
        return new ImportResult(equipos, jugadores, omitidos);
    }

    private Juego obtenerOCrearJuego(VideogameDto v) {
        return juegoRepository.findByIdPandascore(v.id()).orElseGet(() -> {
            Juego j = new Juego();
            j.setIdPandascore(v.id());
            j.setNombre(v.name());
            return juegoRepository.save(j);
        });
    }

    private Equipo guardarEquipo(TeamDto dto, Juego juego) {
        Equipo e = equipoRepository.findByIdApi(dto.id()).orElseGet(Equipo::new);
        e.setIdApi(dto.id());
        e.setJuego(juego);
        e.setNombre(dto.name() == null ? "Sin nombre" : dto.name().trim());
        e.setSiglas(dto.acronym());
        e.setPais(dto.location());
        e.setImagen(dto.imageUrl());
        return equipoRepository.save(e);
    }

    private void guardarJugador(PlayerDto dto, Equipo equipo) {
        Jugador j = jugadorRepository.findByIdApi(dto.id()).orElseGet(Jugador::new);
        j.setIdApi(dto.id());
        j.setEquipo(equipo);
        j.setAlias(dto.name() == null ? "?" : dto.name().trim());
        j.setNombre(nombreCompleto(dto.firstName(), dto.lastName()));
        j.setNacionalidad(dto.nationality());
        j.setImagen(dto.imageUrl());
        jugadorRepository.save(j);
    }

    private String nombreCompleto(String nombre, String apellido) {
        String n = nombre == null ? "" : nombre.trim();
        String a = apellido == null ? "" : apellido.trim();
        String completo = (n + " " + a).trim();
        return completo.isEmpty() ? null : completo;
    }
}