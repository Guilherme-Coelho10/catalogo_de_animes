package br.com.catalogoanimes.dto;

import br.com.catalogoanimes.enums.TrackingStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record TrackingRequest(
    @NotNull(message = "O status é obrigatório")
    TrackingStatus status,

    @Min(value = 0, message = "A nota deve estar entre 0 e 10")
    @Max(value = 10, message = "A nota deve estar entre 0 e 10")
    Integer score
) {
}
