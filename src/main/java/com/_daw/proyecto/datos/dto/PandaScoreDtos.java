package com._daw.proyecto.datos.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class PandaScoreDtos {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record TeamDto(
            Long id,
            String name,
            String acronym,
            String location,
            @JsonProperty("image_url") String imageUrl,
            @JsonProperty("current_videogame") VideogameDto currentVideogame,
            List<PlayerDto> players) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PlayerDto(
            Long id,
            String name,
            @JsonProperty("first_name") String firstName,
            @JsonProperty("last_name") String lastName,
            String nationality,
            @JsonProperty("image_url") String imageUrl) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record VideogameDto(Long id, String name, String slug) {}

    public record ImportResult(int equipos, int jugadores, int omitidos) {}
}