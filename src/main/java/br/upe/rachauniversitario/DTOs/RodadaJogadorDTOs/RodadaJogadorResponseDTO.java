package br.upe.rachauniversitario.DTOs.RodadaJogadorDTOs;

import br.upe.rachauniversitario.DTOs.EstatisticaDTOs.EstatisticaResponseDTO;
import br.upe.rachauniversitario.entities.RodadaJogador;
import br.upe.rachauniversitario.enums.Posicao;

import java.math.BigDecimal;

/** Mercado da rodada: preço, pontos e estatística (null se o jogador não jogou). */
public record RodadaJogadorResponseDTO(Integer idRodadaJogador,
                                       Integer idRodada,
                                       Integer idJogador,
                                       String nomeJogador,
                                       Posicao posicao,
                                       BigDecimal valor,
                                       Float pontos,
                                       EstatisticaResponseDTO estatistica) {
    public static RodadaJogadorResponseDTO fromEntity(RodadaJogador rj) {
        if (rj == null) {
            return null;
        }
        return new RodadaJogadorResponseDTO(
                rj.getIdRodadaJogador(),
                rj.getRodada().getIdRodada(),
                rj.getJogador().getIdJogador(),
                rj.getJogador().getNome(),
                rj.getJogador().getPosicao(),
                rj.getValor_rucoin(),
                rj.getPontos(),
                EstatisticaResponseDTO.fromEntity(rj.getEstatistica())
        );
    }
}
