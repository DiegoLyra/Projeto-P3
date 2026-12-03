
package com.loja.business;

import com.loja.business.interfaces.IItemBusiness;
import com.loja.exceptions.ItemException;
import com.loja.model.Categoria;
import com.loja.model.Fornecedor;
import com.loja.model.Item;
import com.loja.repositories.interfaces.ICategoriaRepository;
import com.loja.repositories.interfaces.IFornecedorRepository;
import com.loja.repositories.interfaces.IItemRepository;

import java.util.Map;

public class ItemBusiness implements IItemBusiness {

    private final IItemRepository repo;
    private final ICategoriaRepository catRepo;
    private final IFornecedorRepository fornRepo;

    public ItemBusiness(
            IItemRepository repo,
            ICategoriaRepository catRepo,
            IFornecedorRepository fornRepo) {
        this.repo = repo;
        this.catRepo = catRepo;
        this.fornRepo = fornRepo;
    }

    @Override
    public void cadastrar(Item item) {
        if (item == null) {
            throw new ItemException("Item inválido!");
        }

        if (item.getId() == null || item.getId().isBlank()) {
            throw new ItemException("ID do item inválido!");
        }

        if (repo.buscar(item.getId()) != null) {
            throw new ItemException("Item já cadastrado: " + item.getNome());
        }

        if (item.getCategoria() == null
                || catRepo.buscar(item.getCategoria().getId()) == null) {
            throw new ItemException("Categoria não cadastrada!");
        }

        if (item.getFornecedor() == null
                || fornRepo.buscar(item.getFornecedor().getId()) == null) {
            throw new ItemException("Fornecedor não cadastrado!");
        }

        if (item.getStatus() == null || item.getStatus().isBlank()) {
            item.setStatus("DISPONIVEL");
        }

        repo.salvar(item);
    }

    @Override
    public Item buscar(String id) {
        if (id == null || id.isBlank()) {
            throw new ItemException("ID do item inválido!");
        }

        Item item = repo.buscar(id);

        if (item == null) {
            throw new ItemException("Item não encontrado: " + id);
        }

        return item;
    }

    @Override
    public Map<String, Item> listar() {
        return repo.listar();
    }

    @Override
    public Map<String, Item> listarPorStatus(String status) {
        return repo.listar(status);
    }

    @Override
    public Map<String, Item> listarPorCategoria(Categoria categoria) {
        if (categoria == null) {
            throw new ItemException("Categoria inválida!");
        }

        if (categoria.getId() == null || categoria.getId().isBlank()) {
            throw new ItemException("ID da categoria inválido!");
        }

        if (catRepo.buscar(categoria.getId()) == null) {
            throw new ItemException(
                    "Categoria não cadastrada: " + categoria.getNome()
            );
        }

        return repo.listar(categoria);
    }

    @Override
    public Map<String, Item> listarPorFornecedor(Fornecedor fornecedor) {
        if (fornecedor == null) {
            throw new ItemException("Fornecedor inválido!");
        }

        if (fornecedor.getId() == null || fornecedor.getId().isBlank()) {
            throw new ItemException("ID do fornecedor inválido!");
        }

        if (fornRepo.buscar(fornecedor.getId()) == null) {
            throw new ItemException(
                    "Fornecedor não cadastrado: " + fornecedor.getNome()
            );
        }

        return repo.listar(fornecedor);
    }

    @Override
    public void atualizar(Item item) {
        if (item == null) {
            throw new ItemException("Item inválido!");
        }

        if (item.getId() == null || item.getId().isBlank()) {
            throw new ItemException("ID do item inválido!");
        }

        if (!repo.atualizar(item)) {
            throw new ItemException("Não foi possível atualizar!");
        }
    }

    @Override
    public void deletar(String id) {
        if (id == null || id.isBlank()) {
            throw new ItemException("ID do item inválido!");
        }

        Item item = repo.buscar(id);

        if (item == null) {
            throw new ItemException("Item não encontrado: " + id);
        }

        if (item.hasHistorico()) {
            throw new ItemException(
                    "O item não pode ser excluído, tem histórico"
            );
        }

        repo.deletar(id);
    }
}
