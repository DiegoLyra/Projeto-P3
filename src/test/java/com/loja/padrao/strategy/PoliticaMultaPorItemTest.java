package com.loja.padrao.strategy;

import com.loja.model.ContratoAluguel;
import com.loja.model.Item;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PoliticaMultaPorItemTest {
    @Test
    void calcular_usaUmaVezEMeiaATaxaDiariaDoItem() {
        Item item = new Item();
        item.setTaxaDiaria(new BigDecimal("50.00"));
        ContratoAluguel contrato = new ContratoAluguel();
        contrato.setItem(item);

        TaxasMulta taxas = new PoliticaMultaPorItem().calcular(contrato, 5);

        assertEquals(0, new BigDecimal("20.00").compareTo(taxas.fixo()));
        assertEquals(0, new BigDecimal("75.00").compareTo(taxas.diario()));
    }
}