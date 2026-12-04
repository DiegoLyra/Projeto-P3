package com.loja.padrao.strategy;

import java.math.BigDecimal;

@FunctionalInterface
public interface IPoliticaPreco {
    BigDecimal calcular(BigDecimal taxaDiaria, long dias);
}