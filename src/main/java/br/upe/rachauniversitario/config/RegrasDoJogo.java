package br.upe.rachauniversitario.config;

import br.upe.rachauniversitario.enums.Posicao;

import java.math.BigDecimal;

/**
 * Todas as regras numéricas do jogo. Para ajustar o jogo, mude só aqui.
 */
public final class RegrasDoJogo {

    private RegrasDoJogo() {
    }

    // Preço
    public static final BigDecimal PRECO_POR_OVERALL = new BigDecimal("0.20");
    public static final BigDecimal PRECO_MINIMO = new BigDecimal("3.00");
    public static final BigDecimal PRECO_MAXIMO = new BigDecimal("20.00");

    // Pontuação
    public static final BigDecimal PONTOS_GOL_GOL = new BigDecimal("8");
    public static final BigDecimal PONTOS_GOL_DEF = new BigDecimal("7");
    public static final BigDecimal PONTOS_GOL_MEI = new BigDecimal("6");
    public static final BigDecimal PONTOS_GOL_ATA = new BigDecimal("5");
    public static final BigDecimal PONTOS_ASSISTENCIA = new BigDecimal("3");
    public static final BigDecimal PONTOS_DEFESA = new BigDecimal("1.5"); // só para GOL
    public static final BigDecimal PONTOS_CARTAO_AMARELO = new BigDecimal("-1");
    public static final BigDecimal PONTOS_CARTAO_VERMELHO = new BigDecimal("-3");

    // Valorização
    public static final BigDecimal VALORIZACAO_PONTO_REFERENCIA = new BigDecimal("4.0");
    public static final BigDecimal VALORIZACAO_FATOR = new BigDecimal("0.2");
    public static final BigDecimal VALORIZACAO_MAX_QUEDA = new BigDecimal("-2.0");
    public static final BigDecimal VALORIZACAO_MAX_ALTA = new BigDecimal("3.0");

    // Dinheiro
    public static final BigDecimal RECOMPENSA_POR_PONTO = new BigDecimal("0.10");

    public static BigDecimal pontosPorGol(Posicao posicao) {
        return switch (posicao) {
            case GOL -> PONTOS_GOL_GOL;
            case DEF -> PONTOS_GOL_DEF;
            case MEI -> PONTOS_GOL_MEI;
            case ATA -> PONTOS_GOL_ATA;
        };
    }
}
