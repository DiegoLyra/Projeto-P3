package com.loja.padrao.strategy;

import com.loja.model.ContratoAluguel;

@FunctionalInterface
public interface IPoliticaMulta {
    TaxasMulta calcular(ContratoAluguel contrato, long diasAtraso);
}