package br.upe.rachauniversitario.calculos;

import br.upe.rachauniversitario.enums.Posicao;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static br.upe.rachauniversitario.config.RegrasDoJogo.*;

/**
 * Converte as estatísticas de um jogador numa rodada em pontos. Classe pura, sem Spring nem banco.
 */
public final class CalculadoraDePontos {

    private CalculadoraDePontos() {
    }

    public static BigDecimal calcular(Posicao posicao, int gols, int assistencias, int defesas,
                                      int amarelos, int vermelhos) {
        if (gols < 0 || assistencias < 0 || defesas < 0 || amarelos < 0 || vermelhos < 0) {
            throw new IllegalArgumentException("Estatísticas não podem ser negativas.");
        }
        BigDecimal pontosDefesa = posicao == Posicao.GOL
                ? PONTOS_DEFESA.multiply(BigDecimal.valueOf(defesas))
                : BigDecimal.ZERO;

        return pontosPorGol(posicao).multiply(BigDecimal.valueOf(gols))
                .add(PONTOS_ASSISTENCIA.multiply(BigDecimal.valueOf(assistencias)))
                .add(pontosDefesa)
                .add(PONTOS_CARTAO_AMARELO.multiply(BigDecimal.valueOf(amarelos)))
                .add(PONTOS_CARTAO_VERMELHO.multiply(BigDecimal.valueOf(vermelhos)))
                .setScale(2, RoundingMode.HALF_UP);
    }

    /** Jogador sem estatística na rodada = não jogou = 0 pontos. */
    public static BigDecimal semEstatistica() {
        return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }
}
