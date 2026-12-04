package br.upe.rachauniversitario.services;

import br.upe.rachauniversitario.DTOs.RodadaDTOS.RodadaResponseDTO;
import br.upe.rachauniversitario.DTOs.RodadaJogadorDTOs.RodadaJogadorResponseDTO;
import br.upe.rachauniversitario.entities.Rodada;

import java.util.List;

public interface RodadaService {
    public RodadaResponseDTO buscarRodadaAtual();
    public RodadaResponseDTO buscarRodada(Integer idRodada);
    public List<RodadaResponseDTO> buscarRodadas();
    public RodadaResponseDTO abrirRodada();
    public List<RodadaJogadorResponseDTO> buscarMercado(Integer idRodada);

    // Uso interno entre services (nunca expor em controller)
    public Rodada buscarRodadaAtualEntidade();
    public Rodada buscarRodadaEntidade(Integer idRodada);
    public void encerrarRodada(Rodada rodada);
}
