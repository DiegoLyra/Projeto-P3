package com.loja.padrao.strategy;

import com.loja.model.ContratoAluguel;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class PoliticaMultaPorItem implements IPoliticaMulta {
    private static final BigDecimal FIXO = new BigDecimal("20.00");
    private static final BigDecimal FATOR = new BigDecimal("1.5");

    @Override
    public TaxasMulta calcular(ContratoAluguel contrato, long diasAtraso) {
        BigDecimal diaria = contrato.getItem().getTaxaDiaria()
                .multiply(FATOR).setScale(2, RoundingMode.HALF_UP);
        return new TaxasMulta(FIXO, diaria);
    }
}