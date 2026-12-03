package br.upe.rachauniversitario.services;

import br.upe.rachauniversitario.DTOs.JogadorDTOs.JogadorRequestDTO;
import br.upe.rachauniversitario.DTOs.JogadorDTOs.JogadorResponseDTO;

import java.util.List;

public interface JogadorService {

    public JogadorResponseDTO criarJogador(JogadorRequestDTO jogador);
    public List<JogadorResponseDTO> criarJogadores(List<JogadorRequestDTO> jogadores);
    public JogadorResponseDTO buscarJogador(Integer idJogador);
    public List<JogadorResponseDTO> buscarJogadores();
    public void deletarJogador(Integer idJogador);
}