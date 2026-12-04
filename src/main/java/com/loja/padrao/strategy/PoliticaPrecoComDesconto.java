package com.loja.padrao.strategy;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class PoliticaPrecoComDesconto implements IPoliticaPreco {
    @Override
    public BigDecimal calcular(BigDecimal taxaDiaria, long dias) {
        BigDecimal bruto = taxaDiaria.multiply(BigDecimal.valueOf(dias));
        BigDecimal desconto = bruto.multiply(percentual(dias));
        return bruto.subtract(desconto).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal percentual(long dias) {
        if (dias >= 30) return new BigDecimal("0.20");
        if (dias >= 7) return new BigDecimal("0.10");
        return BigDecimal.ZERO;
    }
}