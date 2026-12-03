package br.upe.rachauniversitario.DTOs.TimeFantasyDTOs;

import br.upe.rachauniversitario.entities.TimeFantasy;
import java.math.BigDecimal;

public record TimeFantasyResponseDTO(Integer idTime, String nome, BigDecimal orcamento, Float pontuacaoTotal, Integer idUsuario, Integer idTemporada) {
    public static TimeFantasyResponseDTO fromEntity(TimeFantasy time) {
        if (time == null) {
            return null;
        }
        return new TimeFantasyResponseDTO(
                time.getIdTime(),
                time.getNome(),
                time.getOrcamento(),
                time.getPontuacaoTotal(),
                time.getUsuario() != null ? time.getUsuario().getIdUsuario() : null,
                time.getTemporada() != null ? time.getTemporada().getIdTemporada() : null
        );
    }
}