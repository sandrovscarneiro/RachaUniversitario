package br.upe.rachauniversitario.services;


import br.upe.rachauniversitario.DTOs.RodadaDTOS.RodadaResponseDTO;

import br.upe.rachauniversitario.entities.Rodada;

import java.util.List;

public interface RodadaService {
    public RodadaResponseDTO buscarRodadaAtual();
    public RodadaResponseDTO criarRodada();
    public List<RodadaResponseDTO> buscarRodadas();
    // Uso interno entre services (nunca expor em controller)
    public Rodada buscarRodadaAtualEntidade();
}
