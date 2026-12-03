package br.upe.rachauniversitario.DTOs.JogadorDTOs;

import br.upe.rachauniversitario.entities.Jogador;
import br.upe.rachauniversitario.enums.Posicao;
import br.upe.rachauniversitario.enums.StatusJogador;

public record JogadorRequestDTO(String nome, Float altura, Float peso, Posicao posicao, String foto, StatusJogador status) {
    public Jogador toEntity() {
        Jogador jogador = new Jogador();
        jogador.setNome(nome);
        jogador.setAltura(altura);
        jogador.setPeso(peso);
        jogador.setPosicao(posicao);
        jogador.setFoto(foto);
        jogador.setStatus(status);
        return jogador;
    }
}