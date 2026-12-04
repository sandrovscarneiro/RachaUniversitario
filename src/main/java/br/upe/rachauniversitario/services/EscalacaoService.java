package br.upe.rachauniversitario.services;

import br.upe.rachauniversitario.DTOs.EscalacaoDTOs.EscalacaoRequestDTO;
import br.upe.rachauniversitario.DTOs.EscalacaoDTOs.EscalacaoResponseDTO;

public interface EscalacaoService {
    public EscalacaoResponseDTO criarEscalacao(EscalacaoRequestDTO escalacao);
    public EscalacaoResponseDTO buscarEscalacaoAtual(Integer idTime);
    public EscalacaoResponseDTO escalarJogador(Integer idTime, Integer idJogador);
    public EscalacaoResponseDTO removerJogador(Integer idTime, Integer idJogador);
}
