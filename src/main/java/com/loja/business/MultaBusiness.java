
package com.loja.business;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

import com.loja.business.interfaces.IMultaBusiness;
import com.loja.exceptions.MultaException;
import com.loja.model.ContratoAluguel;
import com.loja.model.Multa;
import com.loja.padrao.strategy.IPoliticaMulta;
import com.loja.padrao.strategy.PoliticaMultaPadrao;
import com.loja.padrao.strategy.TaxasMulta;
import com.loja.repositories.interfaces.IMultaRepository;

public class MultaBusiness implements IMultaBusiness {

    private final IMultaRepository multaRepository;
    private final IPoliticaMulta politica;

    public MultaBusiness(IMultaRepository multaRepository) {
        this(multaRepository, new PoliticaMultaPadrao());
    }

    public MultaBusiness(IMultaRepository multaRepository, IPoliticaMulta politica) {
        this.multaRepository = multaRepository;
        this.politica = politica;
    }

    @Override
    public void aplicar(ContratoAluguel contrato) {
        if (contrato == null) {
            throw new MultaException("Não é possível aplicar multa para um contrato nulo.");
        }

        if (contrato.getDataPrevDevolucao() == null) {
            throw new MultaException("A data prevista de devolução não foi informada.");
        }

        if (contrato.getDataEfetivaDevolucao() == null) {
            throw new MultaException("A data efetiva de devolução não foi informada.");
        }

        long diasAtraso = diasDeAtraso(contrato);
        if (diasAtraso <= 0) {
            throw new MultaException("Este contrato não possui dias de atraso para aplicação da multa.");
        }

        TaxasMulta taxas = politica.calcular(contrato, diasAtraso);
        BigDecimal valorAtraso = taxas.fixo().add(
                taxas.diario().multiply(BigDecimal.valueOf(diasAtraso))
        );
        if (valorAtraso.compareTo(BigDecimal.ZERO) <= 0) {
            throw new MultaException("Este contrato não possui dias de atraso para aplicação da multa.");
        }

        Multa novaMulta = new Multa(
                null,
                contrato,
                "Atraso na devolução do item",
                taxas.fixo(),
                taxas.diario(),
                (int) diasAtraso,
                "PENDENTE"
        );

        multaRepository.salvar(novaMulta);
    }

    @Override
    public void quitar(String multaId) {
        if (multaId == null || multaId.isBlank()) {
            throw new MultaException("ID da multa inválido para operação de quitação.");
        }

        Multa existente = multaRepository.buscar(multaId);

        if (existente == null) {
            throw new MultaException("Multa não encontrada para o ID: " + multaId);
        }

        existente.setStatus("QUITADA");
        multaRepository.salvar(existente);
    }

    @Override
    public Map<String, Multa> listarPorCliente(String clienteId) {
        if (clienteId == null || clienteId.isBlank()) {
            throw new MultaException("ID do cliente inválido para a consulta.");
        }

        Map<String, Multa> multasFiltradas = new HashMap<>();

        for (Multa multa : multaRepository.listar().values()) {
            if (multa.getContrato() != null
                    && multa.getContrato().getCliente() != null
                    && clienteId.equals(multa.getContrato().getCliente().getId())) {

                multasFiltradas.put(multa.getId(), multa);
            }
        }

        return multasFiltradas;
    }

    @Override
    public BigDecimal calcularAtraso(ContratoAluguel contrato) {
        if (contrato == null || contrato.getDataPrevDevolucao() == null) {
            return BigDecimal.ZERO;
        }

        long diasAtraso = diasDeAtraso(contrato);

        if (diasAtraso <= 0) {
            return BigDecimal.ZERO;
        }

        TaxasMulta taxas = politica.calcular(contrato, diasAtraso);
        return taxas.fixo().add(taxas.diario().multiply(BigDecimal.valueOf(diasAtraso)));
    }

    private long diasDeAtraso(ContratoAluguel contrato) {
        LocalDate fim = contrato.getDataEfetivaDevolucao() != null
                ? contrato.getDataEfetivaDevolucao()
                : LocalDate.now(ZoneId.systemDefault());
        return ChronoUnit.DAYS.between(contrato.getDataPrevDevolucao(), fim);
    }

    @Override
    public boolean possuiMultaPendente(String clienteId) {
        if (clienteId == null || clienteId.isBlank()) {
            return false;
        }

        for (Multa multa : multaRepository.listar().values()) {
            if (multa.getContrato() != null
                    && multa.getContrato().getCliente() != null
                    && clienteId.equals(multa.getContrato().getCliente().getId())
                    && "PENDENTE".equalsIgnoreCase(multa.getStatus())) {
                return true;
            }
        }

        return false;
    }

    @Override
    public Map<String, Multa> listar() {
        return multaRepository.listar();
    }

    @Override
    public Multa buscar(String id) {
        if (id == null || id.isBlank()) {
            throw new MultaException("ID fornecido é inválido para busca.");
        }

        Multa multa = multaRepository.buscar(id);

        if (multa == null) {
            throw new MultaException("Multa não encontrada para o ID: " + id);
        }

        return multa;
    }

    @Override
    public void atualizar(Multa multa) {
        if (multa == null) {
            throw new MultaException("Multa inválida para atualização!");
        }

        if (multa.getId() == null || multa.getId().isBlank()) {
            throw new MultaException("ID da multa inválido para atualização.");
        }

        buscar(multa.getId());
        multaRepository.atualizar(multa);
    }

    @Override
    public void deletarMulta(String id) {
        if (id == null || id.isBlank()) {
            throw new MultaException("ID inválido para exclusão da multa.");
        }

        boolean deletado = multaRepository.deletar(id);

        if (!deletado) {
            throw new MultaException(
                    "Não foi possível deletar: Multa não encontrada com o ID: " + id
            );
        }
    }
}
