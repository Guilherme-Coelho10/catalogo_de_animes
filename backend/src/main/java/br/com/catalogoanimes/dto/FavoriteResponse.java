package br.com.catalogoanimes.dto;

import java.time.Instant;

public record FavoriteResponse(
    Long id,
    Long animeId,
    String animeTitle,
    Instant createdAt
) {
}
