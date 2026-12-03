
package com.loja.repositories;

import com.loja.model.Categoria;
import com.loja.model.Fornecedor;
import com.loja.model.Item;
import com.loja.repositories.interfaces.IItemRepository;
import com.loja.repositories.jpa.JPAUtil;

import jakarta.persistence.TypedQuery;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ItemPersistenciaJPA implements IItemRepository {

    @Override
    public void salvar(Item item) {
        JPAUtil.write(em -> {
            String id = item.getId().toUpperCase();

            Item existente = em.find(Item.class, id);

            if (existente != null) {
                throw new IllegalArgumentException("Item ja existe: " + id);
            }

            Categoria categoria = em.find(
                    Categoria.class,
                    item.getCategoria().getId().toUpperCase()
            );

            Fornecedor fornecedor = em.find(
                    Fornecedor.class,
                    item.getFornecedor().getId().toUpperCase()
            );

            if (categoria == null || fornecedor == null) {
                throw new IllegalArgumentException(
                        "Categoria ou fornecedor nao encontrado."
                );
            }

            Item paraPersistir = new Item(
                    id,
                    item.getNome(),
                    item.getTaxaDiaria(),
                    item.getValorReposicao(),
                    item.getStatus(),
                    categoria,
                    fornecedor
            );

            paraPersistir.setHistorico(item.hasHistorico());

            em.persist(paraPersistir);

            return null;
        });
    }

    @Override
    public Item buscar(String id) {
        return JPAUtil.read(em ->
                em.find(Item.class, id.toUpperCase())
        );
    }

    @Override
    public Map<String, Item> listar() {
        return JPAUtil.read(em -> {
            TypedQuery<Item> query = em.createQuery(
                    "SELECT i FROM Item i", Item.class
            );

            List<Item> resultados = query.getResultList();

            Map<String, Item> itens = new HashMap<>();

            for (Item item : resultados) {
                itens.put(item.getId(), item);
            }

            return itens;
        });
    }

    @Override
    public Map<String, Item> listar(String status) {
        return JPAUtil.read(em -> {
            TypedQuery<Item> query = em.createQuery(
                    "SELECT i FROM Item i WHERE LOWER(i.status) = LOWER(:status)",
                    Item.class
            );

            query.setParameter("status", status);

            List<Item> resultados = query.getResultList();

            Map<String, Item> itens = new HashMap<>();

            for (Item item : resultados) {
                itens.put(item.getId(), item);
            }

            return itens;
        });
    }

    @Override
    public Map<String, Item> listar(Categoria categoria) {
        return JPAUtil.read(em -> {
            TypedQuery<Item> query = em.createQuery(
                    "SELECT i FROM Item i WHERE i.categoria.id = :categoriaId",
                    Item.class
            );

            query.setParameter(
                    "categoriaId",
                    categoria.getId().toUpperCase()
            );

            List<Item> resultados = query.getResultList();

            Map<String, Item> itens = new HashMap<>();

            for (Item item : resultados) {
                itens.put(item.getId(), item);
            }

            return itens;
        });
    }

    @Override
    public Map<String, Item> listar(Fornecedor fornecedor) {
        return JPAUtil.read(em -> {
            TypedQuery<Item> query = em.createQuery(
                    "SELECT i FROM Item i WHERE i.fornecedor.id = :fornecedorId",
                    Item.class
            );

            query.setParameter(
                    "fornecedorId",
                    fornecedor.getId().toUpperCase()
            );

            List<Item> resultados = query.getResultList();

            Map<String, Item> itens = new HashMap<>();

            for (Item item : resultados) {
                itens.put(item.getId(), item);
            }

            return itens;
        });
    }

    @Override
    public boolean atualizar(Item item) {
        return JPAUtil.write(em -> {
            String id = item.getId().toUpperCase();

            Item existente = em.find(Item.class, id);

            if (existente == null) {
                return false;
            }

            Categoria categoria = em.find(
                    Categoria.class,
                    item.getCategoria().getId().toUpperCase()
            );

            Fornecedor fornecedor = em.find(
                    Fornecedor.class,
                    item.getFornecedor().getId().toUpperCase()
            );

            if (categoria == null || fornecedor == null) {
                throw new IllegalArgumentException(
                        "Categoria ou fornecedor nao encontrado."
                );
            }

            existente.setNome(item.getNome());
            existente.setTaxaDiaria(item.getTaxaDiaria());
            existente.setValorReposicao(item.getValorReposicao());
            existente.setStatus(item.getStatus());
            existente.setCategoria(categoria);
            existente.setFornecedor(fornecedor);
            existente.setHistorico(item.hasHistorico());

            return true;
        });
    }

    @Override
    public boolean deletar(String id) {
        return JPAUtil.write(em -> {
            Item item = em.find(Item.class, id.toUpperCase());

            if (item == null) {
                return false;
            }

            em.remove(item);

            return true;
        });
    }

    @Override
    public void carregarDados() {
        // Os dados são carregados diretamente do banco pelo JPA.
    }

    @Override
    public void salvarDados() {
        // As alterações são persistidas automaticamente pelo JPA.
    }
}
