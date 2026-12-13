package br.com.catalogoanimes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GenreRequest(
    @NotBlank(message = "O nome do gênero é obrigatório")
    @Size(max = 50, message = "O gênero deve ter no máximo 50 caracteres")
    String name
) {
}
