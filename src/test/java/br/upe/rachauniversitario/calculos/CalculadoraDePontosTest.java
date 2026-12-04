package br.upe.rachauniversitario.calculos;

import br.upe.rachauniversitario.enums.Posicao;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CalculadoraDePontosTest {

    private static BigDecimal dec(String v) {
        return new BigDecimal(v).setScale(2);
    }

    @Test
    void golDeCadaPosicao() {
        assertEquals(dec("8.00"), CalculadoraDePontos.calcular(Posicao.GOL, 1, 0, 0, 0, 0));
        assertEquals(dec("7.00"), CalculadoraDePontos.calcular(Posicao.DEF, 1, 0, 0, 0, 0));
        assertEquals(dec("6.00"), CalculadoraDePontos.calcular(Posicao.MEI, 1, 0, 0, 0, 0));
        assertEquals(dec("5.00"), CalculadoraDePontos.calcular(Posicao.ATA, 1, 0, 0, 0, 0));
    }

    @Test
    void defesaValeSoParaGoleiro() {
        assertEquals(dec("3.00"), CalculadoraDePontos.calcular(Posicao.GOL, 0, 0, 2, 0, 0));
        assertEquals(dec("0.00"), CalculadoraDePontos.calcular(Posicao.DEF, 0, 0, 2, 0, 0));
        assertEquals(dec("0.00"), CalculadoraDePontos.calcular(Posicao.ATA, 0, 0, 5, 0, 0));
    }

    @Test
    void cartoes() {
        assertEquals(dec("-1.00"), CalculadoraDePontos.calcular(Posicao.MEI, 0, 0, 0, 1, 0));
        assertEquals(dec("-3.00"), CalculadoraDePontos.calcular(Posicao.MEI, 0, 0, 0, 0, 1));
        assertEquals(dec("-4.00"), CalculadoraDePontos.calcular(Posicao.MEI, 0, 0, 0, 1, 1));
    }

    @Test
    void combinacaoDoExemploDoPrompt() {
        // ATA com 2 gols e 1 assistência = 2×5 + 3 = 13
        assertEquals(dec("13.00"), CalculadoraDePontos.calcular(Posicao.ATA, 2, 1, 0, 0, 0));
    }

    @Test
    void goleiroComDefesasEFrango() {
        // 2 defesas (3,00) + 1 amarelo (-1) = 2,00
        assertEquals(dec("2.00"), CalculadoraDePontos.calcular(Posicao.GOL, 0, 0, 2, 1, 0));
    }

    @Test
    void jogadorSemEstatisticaFazZero() {
        assertEquals(dec("0.00"), CalculadoraDePontos.semEstatistica());
    }

    @Test
    void estatisticaNegativaEhRejeitada() {
        try {
            CalculadoraDePontos.calcular(Posicao.ATA, -1, 0, 0, 0, 0);
            throw new AssertionError("deveria lançar exceção");
        } catch (IllegalArgumentException esperado) {
            // ok
        }
    }
}
