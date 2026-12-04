package br.upe.rachauniversitario.services;

import br.upe.rachauniversitario.DTOs.JogadorDTOs.JogadorRequestDTO;
import br.upe.rachauniversitario.DTOs.JogadorDTOs.JogadorResponseDTO;

import br.upe.rachauniversitario.entities.Jogador;

import java.util.List;

public interface JogadorService {

    public JogadorResponseDTO criarJogador(JogadorRequestDTO jogador);
    public List<JogadorResponseDTO> criarJogadores(List<JogadorRequestDTO> jogadores);
    public JogadorResponseDTO buscarJogador(Integer idJogador);
    public List<JogadorResponseDTO> buscarJogadores();
    public void deletarJogador(Integer idJogador);
    // Uso interno entre services (nunca expor em controller)
    public Jogador buscarEntidade(Integer idJogador);
    public List<Jogador> listarEntidades();
}