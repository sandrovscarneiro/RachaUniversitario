package br.upe.rachauniversitario.services;

import br.upe.rachauniversitario.DTOs.TimeFantasyDTOs.TimeFantasyResponseDTO;
import br.upe.rachauniversitario.entities.TimeFantasy;

import java.math.BigDecimal;
import java.util.List;

public interface TimeFantasyService {
    public TimeFantasyResponseDTO criarTime(String nome, Integer idUsuario);
    public TimeFantasyResponseDTO buscarTime(Integer idTime);
    public List<TimeFantasyResponseDTO> buscarTimes();
    public List<TimeFantasyResponseDTO> criarRanking();
    public void deletarTime(Integer idTime);

    // Uso interno entre services (nunca expor em controller)
    public TimeFantasy buscarEntidade(Integer idTime);
    public TimeFantasy buscarEntidadeComLock(Integer idTime);
    public TimeFantasyResponseDTO debitarOrcamento(Integer idTime, BigDecimal valor);
    public TimeFantasyResponseDTO creditarOrcamento(Integer idTime, BigDecimal valor);
    public TimeFantasyResponseDTO somarPontuacao(Integer idTime, Float pontos);
}
