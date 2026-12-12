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

        @JsonIgnoreProperties(ignoreUnknown = true)
    public record MatchDto(
            Long id,
            String status,
            @JsonProperty("scheduled_at") String scheduledAt,
            @JsonProperty("begin_at") String beginAt,
            @JsonProperty("winner_id") Long winnerId,
            VideogameDto videogame,
            List<OpponentDto> opponents,
            List<ResultDto> results) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record OpponentDto(TeamDto opponent) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ResultDto(Integer score, @JsonProperty("team_id") Long teamId) {}

    public record PartidosResult(int partidos, int omitidos) {}

        @JsonIgnoreProperties(ignoreUnknown = true)
    public record DealDto(
            String title,
            String internalName,
            @JsonProperty("dealID") String dealId,
            @JsonProperty("storeID") String storeId,
            @JsonProperty("gameID") String gameId,
            String salePrice,
            String normalPrice,
            String savings,
            String thumb,
            Long lastChange) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record StoreDto(
            @JsonProperty("storeID") String storeId,
            String storeName) {}

    public record OfertasResult(int ofertas, int omitidas) {}
}