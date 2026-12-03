package br.upe.rachauniversitario.services;

import br.upe.rachauniversitario.DTOs.TimeFantasyDTOs.TimeFantasyResponseDTO;

import java.util.List;

public interface TimeFantasyService {

    public TimeFantasyResponseDTO criarTime(String nome, Integer idUsuario);
    public TimeFantasyResponseDTO buscarTime(Integer idTime);
    public List<TimeFantasyResponseDTO> buscarTimes();
    public List<TimeFantasyResponseDTO> criarRanking();
    public void deletarTime(Integer idTime);
}