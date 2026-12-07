package com.loja.repositories;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.loja.model.Fornecedor;
import com.loja.repositories.interfaces.IFornecedorRepository;
import com.loja.repositories.jpa.JPAUtil;

public class FornecedorPersistenciaJPA implements IFornecedorRepository {

    private static final String QUERY_BUSCAR_POR_ID = "SELECT f FROM Fornecedor f WHERE UPPER(f.id) = :id";

    @Override
    public void salvar(Fornecedor fornecedor) {
        JPAUtil.write(em -> {
            fornecedor.setId(fornecedor.getId().toUpperCase());
            Fornecedor salvo = em.merge(fornecedor);
            fornecedor.setId(salvo.getId());
            return salvo;
        });
    }

    @Override
    public Fornecedor buscar(String id) {
        return JPAUtil.read(em ->
            em.createQuery(
                "SELECT f FROM Fornecedor f WHERE UPPER(f.id) = :id",
                Fornecedor.class
            )
            .setParameter("id", id.toUpperCase())
            .getResultStream()
            .findFirst()
            .orElse(null)
        );
    }

    @Override
    public Map<String, Fornecedor> listar() {
        return JPAUtil.read(em -> {
            List<Fornecedor> lista = em.createQuery(
                "SELECT f FROM Fornecedor f",
                Fornecedor.class
            ).getResultList();

            Map<String, Fornecedor> fornecedores = new HashMap<>();

            for (Fornecedor fornecedor : lista) {
                fornecedores.put(
                    fornecedor.getId().toUpperCase(),
                    fornecedor
                );
            }

            return Collections.unmodifiableMap(fornecedores);
        });
    }

    @Override
    public boolean atualizar(Fornecedor fornecedor) {
        return JPAUtil.write(em -> {
            Fornecedor existente = em.createQuery(
                "SELECT f FROM Fornecedor f WHERE UPPER(f.id) = :id",
                Fornecedor.class
            )
            .setParameter("id", fornecedor.getId().toUpperCase())
            .getResultStream()
            .findFirst()
            .orElse(null);

            if (existente == null) {
                return false;
            }

            existente.setNome(fornecedor.getNome());
            existente.setCnpj(fornecedor.getCnpj());
            existente.setTelefone(fornecedor.getTelefone());
            existente.setHistorico(fornecedor.hasHistorico());

            return true;
        });
    }

    @Override
    public boolean deletar(String id) {
        return JPAUtil.write(em -> {
            Fornecedor fornecedor = em.createQuery(
                "SELECT f FROM Fornecedor f WHERE UPPER(f.id) = :id",
                Fornecedor.class
            )
            .setParameter("id", id.toUpperCase())
            .getResultStream()
            .findFirst()
            .orElse(null);

            if (fornecedor == null) {
                return false;
            }

            em.remove(fornecedor);
            return true;
        });
    }
}