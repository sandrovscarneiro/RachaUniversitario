package br.upe.rachauniversitario.services;

import br.upe.rachauniversitario.DTOs.EscalacaoDTOs.EscalacaoRequestDTO;
import br.upe.rachauniversitario.DTOs.EscalacaoDTOs.EscalacaoResponseDTO;
import br.upe.rachauniversitario.DTOs.EscalacaoDTOs.ResultadoEscalacaoDTO;
import br.upe.rachauniversitario.entities.Rodada;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface EscalacaoService {
    public EscalacaoResponseDTO criarEscalacao(EscalacaoRequestDTO escalacao);
    public EscalacaoResponseDTO buscarEscalacaoAtual(Integer idTime);
    public EscalacaoResponseDTO escalarJogador(Integer idTime, Integer idJogador);
    public EscalacaoResponseDTO removerJogador(Integer idTime, Integer idJogador);

    // Uso interno (apuração): soma pontos e devolução de cada escalação da rodada
    public List<ResultadoEscalacaoDTO> apurarEscalacoes(Rodada rodada, Map<Integer, BigDecimal> pontosPorJogador);
}
