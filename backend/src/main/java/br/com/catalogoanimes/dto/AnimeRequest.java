package br.com.catalogoanimes.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record AnimeRequest(
    @NotBlank(message = "O título é obrigatório")
    @Size(max = 150, message = "O título deve ter no máximo 150 caracteres")
    String title,

    @NotBlank(message = "A sinopse é obrigatória")
    String synopsis,

    @NotEmpty(message = "Informe ao menos um gênero")
    Set<Long> genreIds,

    @NotNull(message = "O número de episódios é obrigatório")
    @Min(value = 1, message = "O número de episódios deve ser maior que zero")
    Integer episodes,

    @NotNull(message = "O ano de lançamento é obrigatório")
    @Min(value = 1888, message = "O ano de lançamento é inválido")
    @Max(value = 2100, message = "O ano de lançamento é inválido")
    Integer releaseYear,

    @NotBlank(message = "O estúdio é obrigatório")
    @Size(max = 100, message = "O estúdio deve ter no máximo 100 caracteres")
    String studio,

    String coverUrl
) {
}
