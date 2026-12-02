
package com.loja.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.loja.model.Fornecedor;
import com.loja.repositories.jpa.JPAUtil;

class FornecedorPersistenciaJPATest {

    private FornecedorPersistenciaJPA repository;

    @BeforeEach
    void setUp() {
        repository = new FornecedorPersistenciaJPA();

        JPAUtil.write(em -> {
            em.createQuery("DELETE FROM Fornecedor").executeUpdate();
            return null;
        });
    }

    @AfterAll
    static void finalizar() {
        JPAUtil.close();
    }

    private Fornecedor criarFornecedor(String id, String nome) {
        return new Fornecedor(
                id,
                nome,
                id.equalsIgnoreCase("F1")
                        ? "12.345.678/0001-90"
                        : "98.765.432/0001-10",
                "(81) 99999-9999"
        );
    }

    @Test
    void deveSalvarFornecedor() {
        repository.salvar(criarFornecedor("F1", "Fornecedor A"));

        Fornecedor resultado = repository.buscar("F1");

        assertNotNull(resultado);
        assertEquals("Fornecedor A", resultado.getNome());
        assertEquals(1, repository.listar().size());
    }

    @Test
    void deveBuscarFornecedorIgnorandoMaiusculasEMinusculas() {
        repository.salvar(criarFornecedor("F1", "Fornecedor A"));

        assertNotNull(repository.buscar("f1"));
        assertNotNull(repository.buscar("F1"));
    }

    @Test
    void deveListarFornecedores() {
        repository.salvar(criarFornecedor("F1", "Fornecedor A"));
        repository.salvar(criarFornecedor("F2", "Fornecedor B"));

        assertEquals(2, repository.listar().size());
        assertTrue(repository.listar().containsKey("F1"));
        assertTrue(repository.listar().containsKey("F2"));
    }

    @Test
    void naoDeveAtualizarFornecedorInexistente() {
        boolean resultado = repository.atualizar(
                criarFornecedor("F10", "Fornecedor A")
        );

        assertFalse(resultado);
    }

    @Test
    void deveAtualizarFornecedorExistente() {
        repository.salvar(criarFornecedor("F1", "Nome Antigo"));

        boolean resultado = repository.atualizar(
                criarFornecedor("F1", "Nome Atualizado")
        );

        assertTrue(resultado);
        assertEquals("Nome Atualizado", repository.buscar("F1").getNome());
    }

    @Test
    void deveDeletarFornecedorExistente() {
        repository.salvar(criarFornecedor("F1", "Fornecedor A"));

        boolean resultado = repository.deletar("F1");

        assertTrue(resultado);
        assertNull(repository.buscar("F1"));
    }

    @Test
    void naoDeveDeletarFornecedorInexistente() {
        boolean resultado = repository.deletar("F10");

        assertFalse(resultado);
    }
}
