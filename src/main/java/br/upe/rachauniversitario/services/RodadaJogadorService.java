package br.upe.rachauniversitario.services;

import br.upe.rachauniversitario.DTOs.RodadaJogadorDTOs.RodadaJogadorResponseDTO;
import br.upe.rachauniversitario.entities.Rodada;
import br.upe.rachauniversitario.entities.RodadaJogador;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface RodadaJogadorService {
    public List<RodadaJogadorResponseDTO> listarPorRodada(Integer idRodada);

    // Uso interno entre services (nunca expor em controller)
    public void gerarRodada(Rodada rodada, Rodada anterior);
    public RodadaJogador obterOuCriarEntidade(Rodada rodada, Integer idJogador);
    public BigDecimal valorNaRodada(Rodada rodada, Integer idJogador);
    public Map<Integer, BigDecimal> apurarPontos(Rodada rodada);
    public void garantirMercado(Rodada rodada);
}
