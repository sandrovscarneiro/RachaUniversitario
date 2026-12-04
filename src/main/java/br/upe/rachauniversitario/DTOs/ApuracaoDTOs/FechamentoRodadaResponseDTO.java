package br.upe.rachauniversitario.DTOs.ApuracaoDTOs;

import java.math.BigDecimal;
import java.util.List;

public record FechamentoRodadaResponseDTO(Integer idRodada,
                                          Integer quantidadeTimes,
                                          List<TimeApuradoDTO> times) {

    public record TimeApuradoDTO(Integer idTime,
                                 BigDecimal pontuacaoRodada,
                                 BigDecimal devolucao,
                                 BigDecimal ganho,
                                 BigDecimal novoOrcamento) {
    }
}
