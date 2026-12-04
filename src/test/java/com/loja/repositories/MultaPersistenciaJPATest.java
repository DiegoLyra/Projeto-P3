
package com.loja.repositories;

import com.loja.model.Categoria;
import com.loja.model.Cliente;
import com.loja.model.ContratoAluguel;
import com.loja.model.Fornecedor;
import com.loja.model.Item;
import com.loja.model.Multa;
import com.loja.repositories.jpa.JPAUtil;

import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class MultaPersistenciaJPATest {

    private MultaPersistenciaJPA repositorio;
    private ContratoPersistenciaJPA contratoRepositorio;

    private Cliente cliente;
    private ContratoAluguel contrato;
    private Item item;
    private Categoria categoria;
    private Fornecedor fornecedor;

    private String prefixoMulta;
    private String idContrato;

    @BeforeEach
    void setUp() {
        repositorio = new MultaPersistenciaJPA();
        contratoRepositorio = new ContratoPersistenciaJPA();

        String identificador = UUID.randomUUID()
                .toString()
                .replace("-", "")
                .toUpperCase();

        prefixoMulta = "MT" + identificador;
        idContrato = "CT" + identificador;

        categoria = new Categoria("CAT" + identificador, "Categoria de teste");
        fornecedor = new Fornecedor(
                "F" + identificador,
                "Fornecedor de teste",
                identificador + "000000000000000000000000",
                "(81) 99999-9999"
        );

        cliente = new Cliente(
                "C" + identificador,
                "João",
                "joao" + identificador + "@email.com",
                "123"
        );

        item = new Item(
                "I" + identificador,
                "Furadeira",
                new BigDecimal("50.00"),
                new BigDecimal("500.00"),
                "DISPONIVEL",
                categoria,
                fornecedor
        );

        JPAUtil.write(em -> {
            em.persist(categoria);
            em.persist(fornecedor);
            em.persist(cliente);
            em.persist(item);
            return null;
        });

        contrato = new ContratoAluguel.Builder()
                .id(idContrato)
                .cliente(cliente)
                .item(item)
                .dataRetirada(LocalDate.of(2025, 1, 10))
                .dataPrevDevolucao(LocalDate.of(2025, 1, 15))
                .valorTotal(new BigDecimal("250.00"))
                .status("ATIVO")
                .build();

        contratoRepositorio.salvar(contrato);
    }

    @AfterEach
    void tearDown() {
        if (idContrato == null) {
            return;
        }

        JPAUtil.write(em -> {

            em.createQuery(
                    "DELETE FROM Multa m WHERE m.contrato.id = :contratoId"
            )
            .setParameter("contratoId", idContrato)
            .executeUpdate();

            ContratoAluguel contratoBanco =
                    em.find(ContratoAluguel.class, idContrato);

            if (contratoBanco != null) {
                em.remove(contratoBanco);
            }

            Item itemBanco = item == null ? null : em.find(Item.class, item.getId());

            if (itemBanco != null) {
                em.remove(itemBanco);
            }

            Cliente clienteBanco = cliente == null ? null : em.find(Cliente.class, cliente.getId());

            if (clienteBanco != null) {
                em.remove(clienteBanco);
            }

            Categoria categoriaBanco = categoria == null ? null : em.find(Categoria.class, categoria.getId());
            Fornecedor fornecedorBanco = fornecedor == null ? null : em.find(Fornecedor.class, fornecedor.getId());

            if (categoriaBanco != null) {
                em.remove(categoriaBanco);
            }
            if (fornecedorBanco != null) {
                em.remove(fornecedorBanco);
            }

            return null;
        });
    }

    private String idMulta(String sufixo) {
        return prefixoMulta + sufixo;
    }

    private Multa criarMulta(
            String id,
            String motivo,
            BigDecimal valorFixo,
            BigDecimal valorDiario,
            int diasAtraso,
            String status) {

        return new Multa(
                id,
                contrato,
                motivo,
                valorFixo,
                valorDiario,
                diasAtraso,
                status
        );
    }

    @Test
    @DisplayName("salvar e buscar: deve recuperar multa salva pelo id")
    void salvar_devePersistir_e_buscarDeveRecuperar() {

        Multa multa = criarMulta(
                idMulta("01"),
                "Atraso na devolução",
                new BigDecimal("15.00"),
                new BigDecimal("5.00"),
                3,
                "PENDENTE"
        );

        repositorio.salvar(multa);

        Multa resultado = repositorio.buscar(idMulta("01"));

        assertNotNull(resultado);
        assertEquals(idMulta("01"), resultado.getId());
        assertEquals("PENDENTE", resultado.getStatus());
        assertEquals("Atraso na devolução", resultado.getMotivo());

        assertEquals(
                0,
                new BigDecimal("30.00").compareTo(resultado.getValorTotal())
        );

        assertEquals(
                cliente.getId(),
                resultado.getContrato().getCliente().getId()
        );
    }

    @Test
    @DisplayName("buscar: deve retornar null quando id não existe")
    void buscar_deveRetornarNull_quandoIdNaoExiste() {
        assertNull(repositorio.buscar(idMulta("INEXISTENTE")));
    }

    @Test
    @DisplayName("salvar: deve normalizar id para maiúsculo")
    void salvar_deveNormalizarId_paraMaiusculo() {

        Multa multa = criarMulta(
                idMulta("01").toLowerCase(),
                "Atraso",
                new BigDecimal("10.00"),
                new BigDecimal("0.00"),
                0,
                "PENDENTE"
        );

        repositorio.salvar(multa);

        assertNotNull(repositorio.buscar(idMulta("01")));
    }

    @Test
    @DisplayName("listar: deve retornar as multas salvas")
    void listar_deveRetornarMultasSalvas() {

        repositorio.salvar(criarMulta(
                idMulta("01"),
                "Atraso",
                new BigDecimal("10.00"),
                new BigDecimal("0.00"),
                0,
                "PENDENTE"
        ));

        repositorio.salvar(criarMulta(
                idMulta("02"),
                "Dano ao item",
                new BigDecimal("50.00"),
                new BigDecimal("0.00"),
                0,
                "QUITADA"
        ));

        Map<String, Multa> resultado = repositorio.listar();

        assertTrue(resultado.containsKey(idMulta("01")));
        assertTrue(resultado.containsKey(idMulta("02")));
    }

    @Test
    @DisplayName("listar por status: deve retornar apenas multas do status informado")
    void listarPorStatus_deveFiltrarMultasCorretamente() {

        repositorio.salvar(criarMulta(
                idMulta("01"),
                "Atraso",
                new BigDecimal("10.00"),
                new BigDecimal("0.00"),
                0,
                "PENDENTE"
        ));

        repositorio.salvar(criarMulta(
                idMulta("02"),
                "Dano ao item",
                new BigDecimal("50.00"),
                new BigDecimal("0.00"),
                0,
                "QUITADA"
        ));

        Map<String, Multa> resultado =
                repositorio.listar("peNdEnTe");

        assertTrue(resultado.containsKey(idMulta("01")));
        assertFalse(resultado.containsKey(idMulta("02")));
    }

    @Test
    @DisplayName("listar por cliente: deve retornar multas do cliente informado")
    void listarPorCliente_deveRetornarMultasDoClienteCorreto() {

        repositorio.salvar(criarMulta(
                idMulta("01"),
                "Atraso",
                new BigDecimal("10.00"),
                new BigDecimal("0.00"),
                0,
                "PENDENTE"
        ));

        Map<String, Multa> resultado = repositorio.listar(cliente);

        assertTrue(resultado.containsKey(idMulta("01")));
    }

    @Test
    @DisplayName("atualizar: deve atualizar multa existente")
    void atualizar_deveRetornarTrue_quandoMultaExiste() {

        Multa multa = criarMulta(
                idMulta("01"),
                "Atraso",
                new BigDecimal("20.00"),
                new BigDecimal("0.00"),
                0,
                "PENDENTE"
        );

        repositorio.salvar(multa);
        multa.setStatus("QUITADA");

        boolean resultado = repositorio.atualizar(multa);

        assertTrue(resultado);
        assertEquals(
                "QUITADA",
                repositorio.buscar(idMulta("01")).getStatus()
        );
    }

    @Test
    @DisplayName("atualizar: deve retornar false quando multa não existe")
    void atualizar_deveRetornarFalse_quandoMultaNaoExiste() {

        Multa multa = criarMulta(
                idMulta("INEXISTENTE"),
                "Atraso",
                new BigDecimal("20.00"),
                new BigDecimal("0.00"),
                0,
                "PENDENTE"
        );

        assertFalse(repositorio.atualizar(multa));
    }

    @Test
    @DisplayName("deletar: deve remover multa existente")
    void deletar_deveRetornarTrue_e_removerMulta() {

        repositorio.salvar(criarMulta(
                idMulta("01"),
                "Atraso",
                new BigDecimal("20.00"),
                new BigDecimal("0.00"),
                0,
                "PENDENTE"
        ));

        boolean resultado = repositorio.deletar(idMulta("01"));

        assertTrue(resultado);
        assertNull(repositorio.buscar(idMulta("01")));
    }

    @Test
    @DisplayName("deletar: deve retornar false quando multa não existe")
    void deletar_deveRetornarFalse_quandoMultaNaoExiste() {
        assertFalse(repositorio.deletar(idMulta("INEXISTENTE")));
    }
}
