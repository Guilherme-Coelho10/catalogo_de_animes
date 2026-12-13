package br.com.catalogoanimes.dto;

import java.time.Instant;
import java.util.Set;

public record AnimeResponse(
    Long id,
    String title,
    String synopsis,
    Set<GenreResponse> genres,
    Integer episodes,
    Integer releaseYear,
    String studio,
    String coverUrl,
    Instant createdAt
) {
}
