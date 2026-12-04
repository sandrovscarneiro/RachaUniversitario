package br.upe.rachauniversitario.services;

import br.upe.rachauniversitario.DTOs.TimeFantasyDTOs.TimeFantasyResponseDTO;

import br.upe.rachauniversitario.entities.TimeFantasy;

import java.util.List;

public interface TimeFantasyService {

    public TimeFantasyResponseDTO criarTime(String nome, Integer idUsuario);
    public TimeFantasyResponseDTO buscarTime(Integer idTime);
    public List<TimeFantasyResponseDTO> buscarTimes();
    public List<TimeFantasyResponseDTO> criarRanking();
    public void deletarTime(Integer idTime);
    // Uso interno entre services (nunca expor em controller)
    public TimeFantasy buscarEntidade(Integer idTime);
}