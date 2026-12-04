package br.upe.rachauniversitario.DTOs.EstatisticaDTOs;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record EstatisticaRequestDTO(
        @NotNull @Min(0) Integer gols,
        @NotNull @Min(0) Integer assistencias,
        @NotNull @Min(0) Integer defesas,
        @NotNull @Min(0) Integer cartoesAmarelos,
        @NotNull @Min(0) Integer cartoesVermelhos) {
}
