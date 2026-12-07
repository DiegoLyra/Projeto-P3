package com.loja.repositories;

import java.util.UUID;

import com.loja.model.Categoria;
import com.loja.model.Fornecedor;
import com.loja.repositories.jpa.JPAUtil;

public final class DadosDeTeste {

    private DadosDeTeste() {
    }

    public static String sufixo() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    }

    public static Categoria persistirCategoria(String sufixo) {
        Categoria categoria = new Categoria("CAT" + sufixo, "Categoria " + sufixo);
        JPAUtil.write(em -> {
            em.persist(categoria);
            return null;
        });
        return categoria;
    }

    public static Fornecedor persistirFornecedor(String sufixo) {
        Fornecedor fornecedor = new Fornecedor("FOR" + sufixo, "Fornecedor " + sufixo,
                "CNPJ-" + sufixo, "81999999999");
        JPAUtil.write(em -> {
            em.persist(fornecedor);
            return null;
        });
        return fornecedor;
    }

    public static void removerCategoria(String id) {
        JPAUtil.write(em -> {
            Categoria c = em.find(Categoria.class, id);
            if (c != null) {
                em.remove(c);
            }
            return null;
        });
    }

    public static void removerFornecedor(String id) {
        JPAUtil.write(em -> {
            Fornecedor f = em.find(Fornecedor.class, id);
            if (f != null) {
                em.remove(f);
            }
            return null;
        });
    }
}