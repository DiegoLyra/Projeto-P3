
package com.loja.repositories;

import com.loja.model.Categoria;
import com.loja.model.Fornecedor;
import com.loja.model.Item;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

import com.loja.repositories.jpa.JPAUtil;

class ItemPersistenciaJPATest {

    private ItemPersistenciaJPA repository;

    private Categoria categoria;
    private Fornecedor fornecedor;

    private String identificador;
    private String itemId;

    @BeforeEach
    void setUp() {
        repository = new ItemPersistenciaJPA();

        identificador = UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase();

        itemId = "I" + identificador;

        categoria = new Categoria("CAT" + identificador, "Categoria de teste");
        fornecedor = new Fornecedor(
                "F" + identificador,
                "Fornecedor de teste",
                identificador + "000000000000000000000000",
                "(81) 99999-9999"
        );

        JPAUtil.write(em -> {
            em.persist(categoria);
            em.persist(fornecedor);
            return null;
        });
    }

    @AfterEach
    void tearDown() {
        if (itemId != null) {
            repository.deletar(itemId);
        }

        JPAUtil.write(em -> {
            Categoria categoriaBanco = em.find(Categoria.class, categoria.getId());
            Fornecedor fornecedorBanco = em.find(Fornecedor.class, fornecedor.getId());

            if (categoriaBanco != null) {
                em.remove(categoriaBanco);
            }
            if (fornecedorBanco != null) {
                em.remove(fornecedorBanco);
            }
            return null;
        });
    }

    private Item criarItem(
            String id,
            String nome,
            String status
    ) {
        return new Item(
                id,
                nome,
                new BigDecimal("10.50"),
                new BigDecimal("100.00"),
                status,
                categoria,
                fornecedor
        );
    }

    @Test
    void deveSalvarItemNoBanco() {
        Item item = criarItem(
                itemId,
                "Furadeira",
                "DISPONIVEL"
        );

        repository.salvar(item);

        Item resultado = repository.buscar(itemId);

        assertNotNull(resultado);
        assertEquals("Furadeira", resultado.getNome());
        assertEquals(itemId, resultado.getId());
    }

    @Test
    void deveBuscarItemIgnorandoMaiusculasEMinusculas() {
        repository.salvar(
                criarItem(itemId, "Furadeira", "DISPONIVEL")
        );

        assertNotNull(repository.buscar(itemId.toLowerCase()));
        assertNotNull(repository.buscar(itemId.toUpperCase()));
    }

    @Test
    void deveListarItens() {
        repository.salvar(
                criarItem(itemId, "Furadeira", "DISPONIVEL")
        );

        Map<String, Item> resultado = repository.listar();

        assertNotNull(resultado);
        assertTrue(resultado.containsKey(itemId));
    }

    @Test
    void deveListarItensPorStatus() {
        repository.salvar(
                criarItem(itemId, "Furadeira", "DISPONIVEL")
        );

        Map<String, Item> resultado =
                repository.listar("disponivel");

        assertNotNull(resultado);
        assertTrue(resultado.containsKey(itemId));
    }

    @Test
    void deveListarItensPorCategoria() {
        repository.salvar(
                criarItem(itemId, "Furadeira", "DISPONIVEL")
        );

        Map<String, Item> resultado =
                repository.listar(categoria);

        assertNotNull(resultado);
        assertTrue(resultado.containsKey(itemId));
    }

    @Test
    void deveListarItensPorFornecedor() {
        repository.salvar(
                criarItem(itemId, "Furadeira", "DISPONIVEL")
        );

        Map<String, Item> resultado =
                repository.listar(fornecedor);

        assertNotNull(resultado);
        assertTrue(resultado.containsKey(itemId));
    }

    @Test
    void deveAtualizarItemExistente() {
        repository.salvar(
                criarItem(itemId, "Nome Antigo", "DISPONIVEL")
        );

        Item atualizado = criarItem(
                itemId,
                "Nome Atualizado",
                "ALUGADO"
        );

        boolean resultado = repository.atualizar(atualizado);

        assertTrue(resultado);

        Item encontrado = repository.buscar(itemId);

        assertNotNull(encontrado);
        assertEquals("Nome Atualizado", encontrado.getNome());
        assertEquals("ALUGADO", encontrado.getStatus());
    }

    @Test
    void naoDeveAtualizarItemInexistente() {
        Item item = criarItem(
                "INEXISTENTE" + identificador,
                "Furadeira",
                "DISPONIVEL"
        );

        boolean resultado = repository.atualizar(item);

        assertFalse(resultado);
    }

    @Test
    void deveDeletarItemExistente() {
        repository.salvar(
                criarItem(itemId, "Furadeira", "DISPONIVEL")
        );

        boolean resultado = repository.deletar(itemId);

        assertTrue(resultado);
        assertNull(repository.buscar(itemId));
    }

    @Test
    void naoDeveDeletarItemInexistente() {
        boolean resultado = repository.deletar(
                "INEXISTENTE" + identificador
        );

        assertFalse(resultado);
    }

    @Test
    void devePersistirRelacionamentosComCategoriaEFornecedor() {
        repository.salvar(
                criarItem(itemId, "Furadeira", "DISPONIVEL")
        );

        Item resultado = repository.buscar(itemId);

        assertNotNull(resultado);
        assertNotNull(resultado.getCategoria());
        assertNotNull(resultado.getFornecedor());

        assertEquals(
                categoria.getId(),
                resultado.getCategoria().getId()
        );

        assertEquals(
                fornecedor.getId(),
                resultado.getFornecedor().getId()
        );
    }

    @Test
    void devePersistirHistoricoDoItem() {
        Item item = criarItem(
                itemId,
                "Furadeira",
                "DISPONIVEL"
        );

        item.setHistorico(true);

        repository.salvar(item);

        Item resultado = repository.buscar(itemId);

        assertNotNull(resultado);
        assertTrue(resultado.hasHistorico());
    }
}
