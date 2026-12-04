package com.loja.padrao.strategy;

import java.math.BigDecimal;

public class PoliticaPrecoPadrao implements IPoliticaPreco {
    @Override
    public BigDecimal calcular(BigDecimal taxaDiaria, long dias) {
        return taxaDiaria.multiply(BigDecimal.valueOf(dias));
    }
}