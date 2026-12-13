package br.com.catalogoanimes.dto;

import br.com.catalogoanimes.enums.TrackingStatus;

import java.time.Instant;

public record TrackingResponse(
    Long id,
    Long animeId,
    String animeTitle,
    TrackingStatus status,
    Integer score,
    Instant updatedAt
) {
}
