package com.loja.padrao.strategy;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PoliticaPrecoTest {
    @Test
    void padrao_multiplicaTaxaPorDias() {
        assertEquals(0, new BigDecimal("250")
                .compareTo(new PoliticaPrecoPadrao().calcular(new BigDecimal("50"), 5)));
    }

    @Test
    void desconto_aplica10PorCentoAPartirDe7Dias() {
        BigDecimal resultado = new PoliticaPrecoComDesconto().calcular(new BigDecimal("50"), 7);
        assertEquals(0, new BigDecimal("315.00").compareTo(resultado));
    }

    @Test
    void desconto_naoAplicaAbaixoDe7Dias() {
        BigDecimal resultado = new PoliticaPrecoComDesconto().calcular(new BigDecimal("50"), 6);
        assertEquals(0, new BigDecimal("300.00").compareTo(resultado));
    }
}