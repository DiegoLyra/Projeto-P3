package com.loja.business;

import com.loja.business.interfaces.IContratoBusiness;
import com.loja.business.interfaces.IItemBusiness;
import com.loja.business.interfaces.IUsuarioBusiness;
import com.loja.exceptions.ContratoException;
import com.loja.model.Cliente;
import com.loja.model.ContratoAluguel;
import com.loja.model.Item;
import com.loja.padrao.strategy.IPoliticaPreco;
import com.loja.padrao.strategy.PoliticaPrecoPadrao;
import com.loja.repositories.interfaces.IContratoRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Collections;
import java.util.Map;
import java.util.UUID;

public class ContratoBusiness implements IContratoBusiness {

    private static final String STATUS_ATIVO = "ATIVO";

    private final IContratoRepository repo;
    private final IItemBusiness itemBusiness;
    private final IUsuarioBusiness usuarioBusiness;
    private final IPoliticaPreco politicaPreco;

    public ContratoBusiness(IContratoRepository repo, IItemBusiness itemBusiness, IUsuarioBusiness usuarioBusiness) {
        this(repo, itemBusiness, usuarioBusiness, new PoliticaPrecoPadrao());
    }

    public ContratoBusiness(IContratoRepository repo, IItemBusiness itemBusiness,
                            IUsuarioBusiness usuarioBusiness, IPoliticaPreco politicaPreco) {
        this.repo = repo;
        this.itemBusiness = itemBusiness;
        this.usuarioBusiness = usuarioBusiness;
        this.politicaPreco = politicaPreco;
    }

    @Override
    public ContratoAluguel registrarAluguel(String clienteId, String itemId, LocalDate dataRetirada, LocalDate dataPrevDevolucao) {
        Cliente cliente = (Cliente) usuarioBusiness.buscarPorId(clienteId);
        if (cliente == null) {
            throw new ContratoException("Cliente não encontrado.");
        }
        if (cliente.isInadimplente()) {
            throw new ContratoException("Cliente inadimplente. Quite as multas pendentes para realizar um novo aluguel.");
        }

        Item item = itemBusiness.buscar(itemId);
        if (item == null) {
            throw new ContratoException("Item não encontrado.");
        }
        if (!item.getStatus().equalsIgnoreCase("DISPONIVEL")) {
            throw new ContratoException("Item indisponível para aluguel. Status atual: " + item.getStatus());
        }

        BigDecimal valorTotal = calcularValor(item, dataRetirada, dataPrevDevolucao);

        ContratoAluguel contrato = new ContratoAluguel.Builder()
                .id(UUID.randomUUID().toString())
                .cliente(cliente)
                .item(item)
                .dataRetirada(dataRetirada)
                .dataPrevDevolucao(dataPrevDevolucao)
                .valorTotal(valorTotal)
                .status(STATUS_ATIVO)
                .build();

        item.setStatus("ALUGADO");
        item.setHistorico(true);
        itemBusiness.atualizar(item);

        usuarioBusiness.registrarHistorico(clienteId);

        repo.salvar(contrato);
        return contrato;
    }

    @Override
    public BigDecimal calcularValor(String itemId, LocalDate retirada, LocalDate devolucao) {
        Item item = itemBusiness.buscar(itemId);
        if (item == null) {
            throw new ContratoException("Item não encontrado.");
        }
        return calcularValor(item, retirada, devolucao);
    }

    private BigDecimal calcularValor(Item item, LocalDate retirada, LocalDate devolucao) {
        long dias = java.time.temporal.ChronoUnit.DAYS.between(retirada, devolucao);
        return politicaPreco.calcular(item.getTaxaDiaria(), dias);
    }

    @Override
    public ContratoAluguel buscar(String id) {
        return repo.buscar(id);
    }

    @Override
    public ContratoAluguel processarDevolucao(String contratoId) {
        ContratoAluguel contrato = repo.buscar(contratoId);
        if (contrato == null) {
            throw new ContratoException("Contrato não encontrado.");
        }
        if (!contrato.getStatus().equalsIgnoreCase(STATUS_ATIVO)) {
            throw new ContratoException("Este contrato não está ativo.");
        }

        contrato.setDataEfetivaDevolucao(LocalDate.now(ZoneId.systemDefault()));
        contrato.setStatus("ENCERRADO");

        Item item = contrato.getItem();
        item.setStatus("DISPONIVEL");
        itemBusiness.atualizar(item);

        repo.atualizar(contrato);
        return contrato;
    }

    @Override
    public Map<String, ContratoAluguel> listarAtivos() {
        return repo.listar(STATUS_ATIVO);
    }

    @Override
    public Map<String, ContratoAluguel> listarPorCliente(String clienteId) {
        Cliente cliente = (Cliente) usuarioBusiness.buscarPorId(clienteId);
        if (cliente == null) {
            return Collections.emptyMap();
        }
        return repo.listar(cliente);
    }

    @Override
    public Map<String, ContratoAluguel> listar() {
        return repo.listar();
    }

    @Override
    public void atualizar(ContratoAluguel contrato) {
        repo.atualizar(contrato);
    }

}