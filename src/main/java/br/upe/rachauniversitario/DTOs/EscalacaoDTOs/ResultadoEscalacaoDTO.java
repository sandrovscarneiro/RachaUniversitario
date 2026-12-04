package br.upe.rachauniversitario.DTOs.EscalacaoDTOs;

import java.math.BigDecimal;

/** Resultado interno da apuração de uma escalação (usado entre services). */
public record ResultadoEscalacaoDTO(Integer idTime, BigDecimal pontuacao, BigDecimal devolucao) {
}
