
package com.loja.repositories.jpa;

import com.loja.model.Categoria;
import com.loja.model.Cliente;
import com.loja.model.ContratoAluguel;
import com.loja.model.Fornecedor;
import com.loja.model.Item;
import com.loja.model.Multa;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class MultaPersistenciaJPATest {

    private MultaPersistenciaJPA repositorio;
    private ContratoPersistenciaJPA contratoRepositorio;

    private Cliente cliente;
    private Item item;
    private ContratoAluguel contrato;

    private String identificador;

    @BeforeEach
    void setUp() {
        repositorio = new MultaPersistenciaJPA();
        contratoRepositorio = new ContratoPersistenciaJPA();

        identificador = UUID.randomUUID().toString().substring(0, 8);

        Categoria categoria = JPAUtil.read(em ->
                em.createQuery(
                        "SELECT c FROM Categoria c",
                        Categoria.class
                )
                .setMaxResults(1)
                .getSingleResult()
        );

        Fornecedor fornecedor = JPAUtil.read(em ->
                em.createQuery(
                        "SELECT f FROM Fornecedor f",
                        Fornecedor.class
                )
                .setMaxResults(1)
                .getSingleResult()
        );

        cliente = new Cliente(
                "C" + identificador,
                "Cliente Teste",
                "00000000000",
                "cliente" + identificador + "@teste.com"
        );

        item = new Item(
                "I" + identificador,
                "Item Teste",
                new BigDecimal("50.00"),
                new BigDecimal("500.00"),
                "DISPONIVEL",
                categoria,
                fornecedor
        );

        JPAUtil.write(em -> {
            em.persist(cliente);
            em.persist(item);
        });

        contrato = ContratoAluguel.builder()
                .id("CT" + identificador)
                .cliente(cliente)
                .item(item)
                .dataInicio(LocalDate.now())
                .dataFimPrevista(LocalDate.now().plusDays(5))
                .valorTotal(new BigDecimal("250.00"))
                .status("ATIVO")
                .build();

        contratoRepositorio.salvar(contrato);
    }

    @AfterEach
    void tearDown() {
        if (contrato != null) {
            JPAUtil.write(em -> {
                em.createQuery(
                        "DELETE FROM Multa m WHERE m.contrato.id = :contratoId"
                )
                .setParameter("contratoId", contrato.getId())
                .executeUpdate();

                ContratoAluguel contratoGerenciado =
                        em.find(ContratoAluguel.class, contrato.getId());

                if (contratoGerenciado != null) {
                    em.remove(contratoGerenciado);
                }

                Item itemGerenciado =
                        em.find(Item.class, item.getId());

                if (itemGerenciado != null) {
                    em.remove(itemGerenciado);
                }

                Cliente clienteGerenciado =
                        em.find(Cliente.class, cliente.getId());

                if (clienteGerenciado != null) {
                    em.remove(clienteGerenciado);
                }
            });
        }
    }

    private Multa criarMulta(String id) {
        return new Multa(
                id,
                contrato,
                "Atraso na devolução",
                new BigDecimal("20.00"),
                new BigDecimal("10.00"),
                2,
                "PENDENTE"
        );
    }

    @Test
    void deveSalvarEBuscarMulta() {
        Multa multa = criarMulta("M" + identificador);

        repositorio.salvar(multa);

        Multa encontrada = repositorio.buscarPorId(multa.getId());

        assertNotNull(encontrada);
        assertEquals(multa.getId(), encontrada.getId());
        assertEquals(contrato.getId(), encontrada.getContrato().getId());
        assertEquals(0, multa.getValorFixo().compareTo(encontrada.getValorFixo()));
    }

    @Test
    void deveRetornarNuloQuandoMultaNaoExistir() {
        Multa encontrada = repositorio.buscarPorId("NAO_EXISTE");

        assertNull(encontrada);
    }

    @Test
    void deveNormalizarIdParaMaiusculo() {
        Multa multa = criarMulta("m" + identificador);

        repositorio.salvar(multa);

        Multa encontrada = repositorio.buscarPorId(
                multa.getId().toUpperCase()
        );

        assertNotNull(encontrada);
    }

    @Test
    void deveListarMultas() {
        Multa multa = criarMulta("M" + identificador);

        repositorio.salvar(multa);

        List<Multa> multas = repositorio.listarTodos();

        assertNotNull(multas);
        assertTrue(
                multas.stream().anyMatch(m -> m.getId().equals(multa.getId()))
        );
    }

    @Test
    void deveListarMultasPorStatus() {
        Multa multa = criarMulta("M" + identificador);

        repositorio.salvar(multa);

        List<Multa> multas = repositorio.listarPorStatus("pendente");

        assertNotNull(multas);
        assertTrue(
                multas.stream().anyMatch(m -> m.getId().equals(multa.getId()))
        );
    }

    @Test
    void deveListarMultasPorCliente() {
        Multa multa = criarMulta("M" + identificador);

        repositorio.salvar(multa);

        List<Multa> multas = repositorio.listarPorCliente(cliente.getId());

        assertNotNull(multas);
        assertTrue(
                multas.stream().anyMatch(m -> m.getId().equals(multa.getId()))
        );
    }

    @Test
    void deveAtualizarMulta() {
        Multa multa = criarMulta("M" + identificador);

        repositorio.salvar(multa);

        multa.setStatus("PAGA");

        repositorio.atualizar(multa);

        Multa atualizada = repositorio.buscarPorId(multa.getId());

        assertNotNull(atualizada);
        assertEquals("PAGA", atualizada.getStatus());
    }

    @Test
    void deveDeletarMulta() {
        Multa multa = criarMulta("M" + identificador);

        repositorio.salvar(multa);

        repositorio.deletar(multa.getId());

        Multa encontrada = repositorio.buscarPorId(multa.getId());

        assertNull(encontrada);
    }

    @Test
    void naoDeveFalharAoDeletarMultaInexistente() {
        assertDoesNotThrow(
                () -> repositorio.deletar("NAO_EXISTE")
        );
    }
}
