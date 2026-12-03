package br.upe.rachauniversitario.DTOs.JogadorDTOs;

import br.upe.rachauniversitario.entities.Jogador;
import br.upe.rachauniversitario.enums.Posicao;
import br.upe.rachauniversitario.enums.StatusJogador;

public record JogadorResponseDTO(Integer idJogador, String nome, Float altura, Float peso, Posicao posicao, String foto, StatusJogador status) {
    public static JogadorResponseDTO fromEntity(Jogador jogador) {
        if (jogador == null) {
            return null;
        }
        return new JogadorResponseDTO(
                jogador.getIdJogador(),
                jogador.getNome(),
                jogador.getAltura(),
                jogador.getPeso(),
                jogador.getPosicao(),
                jogador.getFoto(),
                jogador.getStatus()
        );
    }
}