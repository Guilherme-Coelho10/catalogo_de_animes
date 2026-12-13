package br.com.catalogoanimes.dto;

import br.com.catalogoanimes.enums.TrackingStatus;

public record AnimeFilter(
    String title,
    Long genreId,
    Integer releaseYear,
    String studio,
    Integer episodes,
    TrackingStatus status,
    Boolean favorite
) {
}
