package br.upe.rachauniversitario.calculos;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CalculadoraDeValorTest {

    private static BigDecimal dec(String v) {
        return new BigDecimal(v).setScale(2);
    }

    @Test
    void precoInicialPeloOverall() {
        assertEquals(dec("10.00"), CalculadoraDeValor.precoInicial(50));
    }

    @Test
    void precoInicialRespeitaMinimoEMaximo() {
        assertEquals(dec("3.00"), CalculadoraDeValor.precoInicial(5));
        assertEquals(dec("20.00"), CalculadoraDeValor.precoInicial(200));
    }

    @Test
    void acimaDaReferenciaSobe() {
        // 13 pontos: (13 − 4) × 0,2 = +1,80
        assertEquals(dec("11.80"), CalculadoraDeValor.proximoPreco(dec("10.00"), new BigDecimal("13.00")));
    }

    @Test
    void abaixoDaReferenciaCai() {
        // 0 pontos: (0 − 4) × 0,2 = −0,80
        assertEquals(dec("9.20"), CalculadoraDeValor.proximoPreco(dec("10.00"), new BigDecimal("0.00")));
    }

    @Test
    void exatamenteNaReferenciaNaoMuda() {
        assertEquals(dec("10.00"), CalculadoraDeValor.proximoPreco(dec("10.00"), new BigDecimal("4.00")));
    }

    @Test
    void altaETetoDeAltaDe3() {
        // 50 pontos: (50 − 4) × 0,2 = 9,20, limitado a +3,00
        assertEquals(dec("13.00"), CalculadoraDeValor.proximoPreco(dec("10.00"), new BigDecimal("50.00")));
    }

    @Test
    void quedaETetoDeQuedaDe2() {
        // −40 pontos: −8,80, limitado a −2,00
        assertEquals(dec("8.00"), CalculadoraDeValor.proximoPreco(dec("10.00"), new BigDecimal("-40.00")));
    }

    @Test
    void precoNuncaFicaAbaixoDoMinimo() {
        assertEquals(dec("3.00"), CalculadoraDeValor.proximoPreco(dec("3.00"), new BigDecimal("0.00")));
    }

    @Test
    void precoNuncaPassaDoMaximo() {
        assertEquals(dec("20.00"), CalculadoraDeValor.proximoPreco(dec("19.50"), new BigDecimal("50.00")));
    }
}
