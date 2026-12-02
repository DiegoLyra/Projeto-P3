
package com.loja.business;

import com.loja.business.interfaces.IFornecedorBusiness;
import com.loja.exceptions.FornecedorException;
import com.loja.model.Fornecedor;
import com.loja.repositories.interfaces.IFornecedorRepository;

import java.util.Map;

public class FornecedorBusiness implements IFornecedorBusiness {

    private final IFornecedorRepository repo;

    public FornecedorBusiness(IFornecedorRepository repo) {
        this.repo = repo;
    }

    @Override
    public Map<String, Fornecedor> listar() {
        return repo.listar();
    }

    @Override
    public void cadastrar(Fornecedor fornecedor) {
        if (fornecedor == null) {
            throw new FornecedorException(
                    "Não foi possivel cadastrar o objeto fornecedor!"
            );
        }

        if (fornecedor.getId() == null || fornecedor.getId().isBlank()) {
            throw new FornecedorException(
                    "Não foi possível cadastrar o fornecedor: Falha no ID"
            );
        }

        if (fornecedor.getNome() == null || fornecedor.getNome().isBlank()) {
            throw new FornecedorException(
                    "Não foi possível cadastrar o fornecedor: Falha no nome"
            );
        }

        Fornecedor fornecedorExistente = repo.buscar(fornecedor.getId());

        if (fornecedorExistente != null) {
            throw new FornecedorException(
                    "Já existe outro fornecedor com esse ID: "
                    + fornecedorExistente.getNome()
            );
        }

        boolean nomeExiste = repo.listar()
                .values()
                .stream()
                .anyMatch(f -> f.getNome().equalsIgnoreCase(fornecedor.getNome()));

        if (nomeExiste) {
            throw new FornecedorException(
                    "Já existe um fornecedor com o nome: " + fornecedor.getNome()
            );
        }

        repo.salvar(fornecedor);
    }

    @Override
    public Fornecedor buscar(String id) {
        if (id == null || id.isBlank()) {
            throw new FornecedorException("Id do fornecedor inválido");
        }

        Fornecedor fornecedor = repo.buscar(id);

        if (fornecedor == null) {
            throw new FornecedorException("Fornecedor não encontrado!");
        }

        return fornecedor;
    }

    @Override
    public void atualizar(Fornecedor fornecedor) {
        if (fornecedor == null) {
            throw new FornecedorException("Fornecedor inválido!");
        }

        if (fornecedor.getId() == null || fornecedor.getId().isBlank()) {
            throw new FornecedorException("Id do fornecedor inválido!");
        }

        if (fornecedor.getNome() == null || fornecedor.getNome().isBlank()) {
            throw new FornecedorException("Nome do fornecedor inválido!");
        }

        if (!repo.atualizar(fornecedor)) {
            throw new FornecedorException("Não foi possível atualizar!");
        }
    }

    @Override
    public void deletar(String id) {
        if (id == null || id.isBlank()) {
            throw new FornecedorException("Id do fornecedor inválido!");
        }

        Fornecedor fornecedor = repo.buscar(id);

        if (fornecedor == null) {
            throw new FornecedorException(
                    "Fornecedor não encontrado: " + id
            );
        }

        if (fornecedor.hasHistorico()) {
            throw new FornecedorException(
                    "O fornecedor não pode ser excluído, tem histórico"
            );
        }

        repo.deletar(id);
    }
}
