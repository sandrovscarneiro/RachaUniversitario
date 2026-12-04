package br.upe.rachauniversitario.calculos;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static br.upe.rachauniversitario.config.RegrasDoJogo.*;

/**
 * Calcula o preço dos jogadores. Classe pura, sem Spring nem banco.
 */
public final class CalculadoraDeValor {

    private CalculadoraDeValor() {
    }

    /** Preço para quem não tem histórico: overall × PRECO_POR_OVERALL, dentro dos limites. */
    public static BigDecimal precoInicial(int overall) {
        return limitar(BigDecimal.valueOf(overall).multiply(PRECO_POR_OVERALL));
    }

    /**
     * Preço da próxima rodada para quem jogou (tinha estatística) na anterior.
     * A variação depende da distância dos pontos até a referência, com teto de queda e alta.
     */
    public static BigDecimal proximoPreco(BigDecimal valorAnterior, BigDecimal pontosAnterior) {
        BigDecimal variacao = pontosAnterior.subtract(VALORIZACAO_PONTO_REFERENCIA)
                .multiply(VALORIZACAO_FATOR)
                .setScale(2, RoundingMode.HALF_UP)
                .max(VALORIZACAO_MAX_QUEDA)
                .min(VALORIZACAO_MAX_ALTA);
        return limitar(valorAnterior.add(variacao));
    }

    public static BigDecimal limitar(BigDecimal valor) {
        return valor.max(PRECO_MINIMO).min(PRECO_MAXIMO).setScale(2, RoundingMode.HALF_UP);
    }
}
