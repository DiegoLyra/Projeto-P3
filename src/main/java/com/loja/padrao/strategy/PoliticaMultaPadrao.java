package com.loja.padrao.strategy;

import com.loja.model.ContratoAluguel;

import java.math.BigDecimal;

public class PoliticaMultaPadrao implements IPoliticaMulta {
    private static final TaxasMulta TAXAS =
            new TaxasMulta(new BigDecimal("20.00"), new BigDecimal("5.50"));

    @Override
    public TaxasMulta calcular(ContratoAluguel contrato, long diasAtraso) {
        return TAXAS;
    }
}