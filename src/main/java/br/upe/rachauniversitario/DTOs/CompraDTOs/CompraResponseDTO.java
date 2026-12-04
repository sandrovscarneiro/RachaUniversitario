package br.upe.rachauniversitario.DTOs.CompraDTOs;

import java.math.BigDecimal;

public record CompraResponseDTO(
        Integer idTime,
        Integer idJogador,
        BigDecimal valorPago,
        BigDecimal orcamentoRestante
) {
}