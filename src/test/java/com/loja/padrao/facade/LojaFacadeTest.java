
package com.loja.padrao.facade;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.loja.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.mockito.ArgumentMatchers.any;
import org.mockito.Mock;

import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.loja.business.interfaces.ICategoriaBusiness;
import com.loja.business.interfaces.IContratoBusiness;
import com.loja.business.interfaces.IFornecedorBusiness;
import com.loja.business.interfaces.IItemBusiness;
import com.loja.business.interfaces.IMultaBusiness;
import com.loja.business.interfaces.IUsuarioBusiness;
import com.loja.exceptions.ItemException;

import java.nio.file.Path;
import java.nio.file.Paths;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class LojaFacadeTest {

    @Mock
    private IUsuarioBusiness usuarioBusiness;

    @Mock
    private IItemBusiness itemBusiness;

    @Mock
    private ICategoriaBusiness categoriaBusiness;

    @Mock
    private IFornecedorBusiness fornecedorBusiness;

    @Mock
    private IContratoBusiness contratoBusiness;

    @Mock
    private IMultaBusiness multaBusiness;

    private LojaFacade facade;

    private static final Path SEED_PATH = Paths.get("dados", "categorias-seed.sql");
    private static final String JDBC_URL = "jdbc:sqlite:loja_aluga_tudo.db?foreign_keys=true";

    @BeforeEach
    void setUp() {
        when(categoriaBusiness.listar()).thenReturn(Map.of("X", new Categoria("X", "x")));
        when(itemBusiness.listar()).thenReturn(Collections.emptyMap());
        when(contratoBusiness.listar()).thenReturn(Collections.emptyMap());
        when(multaBusiness.listar()).thenReturn(Collections.emptyMap());

        facade = LojaFacade.builder()
                .usuarioBusiness(usuarioBusiness)
                .itemBusiness(itemBusiness)
                .categoriaBusiness(categoriaBusiness)
                .fornecedorBusiness(fornecedorBusiness)
                .contratoBusiness(contratoBusiness)
                .multaBusiness(multaBusiness)
                .seedPath(SEED_PATH)
                .jdbcUrl(JDBC_URL)
                .build();

        clearInvocations(
                usuarioBusiness,
                itemBusiness,
                categoriaBusiness,
                fornecedorBusiness,
                contratoBusiness,
                multaBusiness
        );
    }

    @Test
    @DisplayName("cadastrarCliente: deve delegar para usuarioBusiness quando cliente não é nulo")
    void cadastrarCliente_deveDelegar_quandoClienteValido() {
        Cliente cliente = new Cliente("1", "João", "joao@email.com", "123");

        facade.cadastrarCliente(cliente);

        verify(usuarioBusiness).cadastrar(cliente);
    }

    @Test
    @DisplayName("cadastrarCliente: deve lançar exceção quando cliente é nulo")
    void cadastrarCliente_deveLancarExcecao_quandoNulo() {
        assertThrows(
                IllegalArgumentException.class,
                () -> facade.cadastrarCliente(null)
        );

        verifyNoInteractions(usuarioBusiness);
    }

    @Test
    @DisplayName("cadastrarFuncionario: deve lançar exceção quando funcionário é nulo")
    void cadastrarFuncionario_deveLancarExcecao_quandoNulo() {
        assertThrows(
                IllegalArgumentException.class,
                () -> facade.cadastrarFuncionario(null)
        );

        verifyNoInteractions(usuarioBusiness);
    }

    @Test
    @DisplayName("cadastrarAdm: deve lançar exceção quando administrador é nulo")
    void cadastrarAdm_deveLancarExcecao_quandoNulo() {
        assertThrows(
                IllegalArgumentException.class,
                () -> facade.cadastrarAdm(null)
        );

        verifyNoInteractions(usuarioBusiness);
    }

    @Test
    @DisplayName("buscarUsuario: deve delegar quando id é válido")
    void buscarUsuario_deveDelegar_quandoIdValido() {
        Cliente cliente = new Cliente("1", "João", "joao@email.com", "123");

        when(usuarioBusiness.buscarPorId("1")).thenReturn(cliente);

        Usuario resultado = facade.buscarUsuario("1");

        assertEquals(cliente, resultado);
        verify(usuarioBusiness).buscarPorId("1");
    }

    @Test
    @DisplayName("buscarUsuario: deve lançar exceção quando id é nulo ou vazio")
    void buscarUsuario_deveLancarExcecao_quandoIdInvalido() {
        assertThrows(
                IllegalArgumentException.class,
                () -> facade.buscarUsuario(null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> facade.buscarUsuario("  ")
        );

        verifyNoInteractions(usuarioBusiness);
    }

    @Test
    @DisplayName("autenticarUsuario: deve lançar exceção quando email ou senha são nulos")
    void autenticarUsuario_deveLancarExcecao_quandoEmailOuSenhaNulos() {
        assertThrows(
                IllegalArgumentException.class,
                () -> facade.autenticarUsuario(null, "123")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> facade.autenticarUsuario("a@a.com", null)
        );

        verifyNoInteractions(usuarioBusiness);
    }

    @Test
    @DisplayName("autenticarUsuario: deve delegar quando email e senha são válidos")
    void autenticarUsuario_deveDelegar_quandoValido() {
        Cliente cliente = new Cliente("1", "João", "joao@email.com", "123");

        when(usuarioBusiness.autenticar("joao@email.com", "123"))
                .thenReturn(cliente);

        Usuario resultado = facade.autenticarUsuario("joao@email.com", "123");

        assertEquals(cliente, resultado);
    }

    @Test
    @DisplayName("listarUsuarioPorPerfil: deve lançar exceção quando perfil é inválido")
    void listarUsuarioPorPerfil_deveLancarExcecao_quandoPerfilInvalido() {
        assertThrows(
                IllegalArgumentException.class,
                () -> facade.listarUsuarioPorPerfil(null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> facade.listarUsuarioPorPerfil("")
        );
    }

    @Test
    @DisplayName("atualizarUsuario: deve lançar exceção quando usuário é nulo")
    void atualizarUsuario_deveLancarExcecao_quandoNulo() {
        assertThrows(
                IllegalArgumentException.class,
                () -> facade.atualizarUsuario("1", null)
        );
    }

    @Test
    @DisplayName("atualizarUsuario: deve lançar exceção quando o id não corresponde ao usuário")
    void atualizarUsuario_deveLancarExcecao_quandoIdDivergente() {
        Cliente cliente = new Cliente("2", "João", "joao@email.com", "Senha@123");

        assertThrows(
                IllegalArgumentException.class,
                () -> facade.atualizarUsuario("1", cliente)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> facade.atualizarUsuario(null, cliente)
        );

        verifyNoInteractions(usuarioBusiness);
    }

    @Test
    @DisplayName("atualizarUsuario: deve delegar quando o id confere")
    void atualizarUsuario_deveDelegar_quandoIdConfere() {
        Cliente cliente = new Cliente("1", "João", "joao@email.com", "Senha@123");

        facade.atualizarUsuario("1", cliente);

        verify(usuarioBusiness).atualizar(cliente);
    }

    @Test
    @DisplayName("encerrarSessao: deve delegar para usuarioBusiness")
    void encerrarSessao_deveDelegar() {
        facade.encerrarSessao();

        verify(usuarioBusiness).encerrarSessao();
    }

    @Test
    @DisplayName("desativarUsuario: deve delegar para usuarioBusiness")
    void desativarUsuario_deveDelegar() {
        facade.desativarUsuario("1");

        verify(usuarioBusiness).desativar("1");
    }

    @Test
    @DisplayName("cadastrarCliente(nome, email, senha): deve delegar para usuarioBusiness")
    void cadastrarClienteComDados_deveDelegar() {
        Cliente esperado = new Cliente(
                "USR001",
                "João",
                "joao@email.com",
                "Senha@123"
        );

        when(usuarioBusiness.cadastrarCliente(
                "João",
                "joao@email.com",
                "Senha@123"
        )).thenReturn(esperado);

        assertSame(
                esperado,
                facade.cadastrarCliente("João", "joao@email.com", "Senha@123")
        );
    }

    @Test
    @DisplayName("desativarUsuario: deve lançar exceção quando id é inválido")
    void desativarUsuario_deveLancarExcecao_quandoIdInvalido() {
        assertThrows(
                IllegalArgumentException.class,
                () -> facade.desativarUsuario(" ")
        );

        verifyNoInteractions(usuarioBusiness);
    }

    @Test
    @DisplayName("buscarContrato: deve lançar exceção quando id é inválido")
    void buscarContrato_deveLancarExcecao_quandoIdInvalido() {
        assertThrows(
                IllegalArgumentException.class,
                () -> facade.buscarContrato(null)
        );

        verifyNoInteractions(contratoBusiness);
    }

    @Test
    @DisplayName("processarDevolucao: deve aplicar multa quando há atraso")
    void processarDevolucao_deveAplicarMulta_quandoHaAtraso() {
        ContratoAluguel contrato = new ContratoAluguel();
        contrato.setId("CT1");

        when(contratoBusiness.processarDevolucao("CT1"))
                .thenReturn(contrato);

        when(multaBusiness.calcularAtraso(contrato))
                .thenReturn(new BigDecimal("30.00"));

        ContratoAluguel resultado = facade.processarDevolucao("CT1");

        assertEquals(contrato, resultado);
        verify(multaBusiness).aplicar(contrato);
    }

    @Test
    @DisplayName("processarDevolucao: não deve aplicar multa quando não há atraso")
    void processarDevolucao_naoDeveAplicarMulta_quandoSemAtraso() {
        ContratoAluguel contrato = new ContratoAluguel();
        contrato.setId("CT1");

        when(contratoBusiness.processarDevolucao("CT1"))
                .thenReturn(contrato);

        when(multaBusiness.calcularAtraso(contrato))
                .thenReturn(BigDecimal.ZERO);

        facade.processarDevolucao("CT1");

        verify(multaBusiness, never()).aplicar(any());
    }

    @Test
    @DisplayName("processarDevolucao: deve lançar exceção quando id é inválido")
    void processarDevolucao_deveLancarExcecao_quandoIdInvalido() {
        assertThrows(
                IllegalArgumentException.class,
                () -> facade.processarDevolucao("")
        );

        verifyNoInteractions(contratoBusiness, multaBusiness);
    }

    @Test
    @DisplayName("consultarHistoricoCliente: deve lançar exceção quando id do cliente é inválido")
    void consultarHistoricoCliente_deveLancarExcecao_quandoIdInvalido() {
        assertThrows(
                IllegalArgumentException.class,
                () -> facade.consultarHistoricoCliente(null)
        );

        verifyNoInteractions(contratoBusiness);
    }

    @Test
    @DisplayName("atualizarItem: deve delegar quando status não muda")
    void atualizarItem_deveDelegar_quandoStatusIgual() {
        Item existente = new Item();
        existente.setId("I1");
        existente.setStatus("DISPONIVEL");

        when(itemBusiness.buscar("I1")).thenReturn(existente);

        Item atualizado = new Item();
        atualizado.setId("I1");
        atualizado.setStatus("DISPONIVEL");

        facade.atualizarItem(atualizado);

        verify(itemBusiness).atualizar(atualizado);
    }

    @Test
    @DisplayName("atualizarItem: deve lançar exceção quando status é alterado diretamente")
    void atualizarItem_deveLancarExcecao_quandoStatusMuda() {
        Item existente = new Item();
        existente.setId("I1");
        existente.setStatus("DISPONIVEL");

        when(itemBusiness.buscar("I1")).thenReturn(existente);

        Item atualizado = new Item();
        atualizado.setId("I1");
        atualizado.setStatus("ALUGADO");

        assertThrows(
                ItemException.class,
                () -> facade.atualizarItem(atualizado)
        );

        verify(itemBusiness, never()).atualizar(any());
    }

    @Test
    @DisplayName("aplicarMulta: deve lançar exceção quando contrato é nulo")
    void aplicarMulta_deveLancarExcecao_quandoContratoNulo() {
        assertThrows(
                IllegalArgumentException.class,
                () -> facade.aplicarMulta(null)
        );

        verifyNoInteractions(multaBusiness);
    }

    @Test
    @DisplayName("quitarMulta: deve lançar exceção quando id é inválido")
    void quitarMulta_deveLancarExcecao_quandoIdInvalido() {
        assertThrows(
                IllegalArgumentException.class,
                () -> facade.quitarMulta(" ")
        );

        verifyNoInteractions(multaBusiness);
    }

    @Test
    @DisplayName("possuiMultaPendente: deve retornar false quando id do cliente é inválido, sem consultar o repositório")
    void possuiMultaPendente_deveRetornarFalse_quandoIdInvalido() {
        assertFalse(facade.possuiMultaPendente(null));
        assertFalse(facade.possuiMultaPendente(""));

        verifyNoInteractions(multaBusiness);
    }

    @Test
    @DisplayName("possuiMultaPendente: deve delegar quando id é válido")
    void possuiMultaPendente_deveDelegar_quandoIdValido() {
        when(multaBusiness.possuiMultaPendente("C1")).thenReturn(true);

        assertTrue(facade.possuiMultaPendente("C1"));
    }

    @Test
    @DisplayName("listarMultaPorCliente: deve lançar exceção quando id do cliente é inválido")
    void listarMultaPorCliente_deveLancarExcecao_quandoIdInvalido() {
        assertThrows(
                IllegalArgumentException.class,
                () -> facade.listarMultaPorCliente(null)
        );
    }

    @Test
    @DisplayName("deletarMulta: deve lançar exceção quando id é inválido")
    void deletarMulta_deveLancarExcecao_quandoIdInvalido() {
        assertThrows(
                IllegalArgumentException.class,
                () -> facade.deletarMulta("")
        );

        verifyNoInteractions(multaBusiness);
    }

    @Test
    @DisplayName("gerarRelatorioItensAlugados: deve retornar mensagem padrão quando não há ativos")
    void gerarRelatorioItensAlugados_deveRetornarMensagemPadrao_quandoVazio() {
        when(contratoBusiness.listarAtivos()).thenReturn(Collections.emptyMap());

        String relatorio = facade.gerarRelatorioItensAlugados();

        assertEquals("Nenhum item alugado no momento.", relatorio);
    }

    @Test
    @DisplayName("gerarRelatorioFaturamento: deve lançar exceção quando datas são inválidas")
    void gerarRelatorioFaturamento_deveLancarExcecao_quandoDataInicialAposFinal() {
        LocalDate inicio = LocalDate.of(2025, 2, 1);
        LocalDate fim = LocalDate.of(2025, 1, 1);

        assertThrows(
                IllegalArgumentException.class,
                () -> facade.gerarRelatorioFaturamento(inicio, fim)
        );
    }

    @Test
    @DisplayName("gerarRelatorioFaturamento: deve lançar exceção quando datas são nulas")
    void gerarRelatorioFaturamento_deveLancarExcecao_quandoDatasNulas() {
        LocalDate agora = LocalDate.now();

        assertThrows(
                IllegalArgumentException.class,
                () -> facade.gerarRelatorioFaturamento(null, agora)
        );
    }

    @Test
    @DisplayName("listarItensDisponiveis: deve delegar para itemBusiness com o status DISPONIVEL")
    void listarItensDisponiveis_deveDelegarComStatusDisponivel() {
        Map<String, Item> disponiveis = Map.of("I1", new Item());

        when(itemBusiness.listarPorStatus("DISPONIVEL"))
                .thenReturn(disponiveis);

        Map<String, Item> resultado = facade.listarItensDisponiveis();

        assertEquals(disponiveis, resultado);
    }

    @Test
    @DisplayName("listarContratosAtivos: deve delegar para contratoBusiness")
    void listarContratosAtivos_deveDelegar() {
        facade.listarContratosAtivos();

        verify(contratoBusiness).listarAtivos();
    }

    private static final ZoneId FUSO = ZoneId.of("America/Recife");

    private final Cliente clienteBase = new Cliente("C1", "João", "joao@email.com", "Senha@123");
    private final Item itemBase = new Item("I1", "Furadeira", new BigDecimal("10.00"),
            new BigDecimal("100.00"), "ALUGADO", null, null);

    private ContratoAluguel contrato(String id, String status, LocalDate prev,
                                     LocalDate efetiva, String valor) {
        return new ContratoAluguel.Builder()
                .id(id)
                .cliente(clienteBase)
                .item(itemBase)
                .dataRetirada(LocalDate.of(2025, 1, 1))
                .dataPrevDevolucao(prev)
                .dataEfetivaDevolucao(efetiva)
                .valorTotal(new BigDecimal(valor))
                .status(status)
                .build();
    }

    private Multa multa(String id, ContratoAluguel contrato, String status) {
        return new Multa(id, contrato, "Atraso", new BigDecimal("20.00"),
                new BigDecimal("5.00"), 2, status); // total = 30.00
    }

    @Test
    @DisplayName("cadastrarFuncionario: deve delegar quando válido")
    void cadastrarFuncionario_deveDelegar() {
        Funcionario f = new Funcionario("F1", "Ana", "ana@email.com", "Senha@123", "Caixa");

        facade.cadastrarFuncionario(f);

        verify(usuarioBusiness).cadastrar(f);
    }

    @Test
    @DisplayName("cadastrarAdm: deve delegar quando válido")
    void cadastrarAdm_deveDelegar() {
        Administrador a = new Administrador("A1", "Eve", "eve@email.com", "Senha@123");

        facade.cadastrarAdm(a);

        verify(usuarioBusiness).cadastrar(a);
    }

    @Test
    @DisplayName("listarUsuario: deve devolver o mapa do business")
    void listarUsuario_deveDelegar() {
        Map<String, Usuario> mapa = Map.of("C1", clienteBase);
        when(usuarioBusiness.listar()).thenReturn(mapa);

        assertSame(mapa, facade.listarUsuario());
    }

    @Test
    @DisplayName("listarUsuarioPorPerfil: deve delegar quando perfil é válido")
    void listarUsuarioPorPerfil_deveDelegar() {
        Map<String, Usuario> mapa = Map.of("C1", clienteBase);
        when(usuarioBusiness.listarPorPerfil("CLIENTE")).thenReturn(mapa);

        assertSame(mapa, facade.listarUsuarioPorPerfil("CLIENTE"));
    }

    @Test
    @DisplayName("registrarAluguel: deve delegar com todos os parâmetros")
    void registrarAluguel_deveDelegar() {
        LocalDate retirada = LocalDate.of(2025, 1, 1);
        LocalDate devolucao = LocalDate.of(2025, 1, 5);
        ContratoAluguel esperado = contrato("CT1", "ATIVO", devolucao, null, "40.00");
        when(contratoBusiness.registrarAluguel("C1", "I1", retirada, devolucao)).thenReturn(esperado);

        assertSame(esperado, facade.registrarAluguel("C1", "I1", retirada, devolucao));
    }

    @Test
    @DisplayName("calcularValorAluguel: deve delegar para contratoBusiness")
    void calcularValorAluguel_deveDelegar() {
        LocalDate retirada = LocalDate.of(2025, 1, 1);
        LocalDate devolucao = LocalDate.of(2025, 1, 4);
        when(contratoBusiness.calcularValor("I1", retirada, devolucao)).thenReturn(new BigDecimal("30.00"));

        assertEquals(new BigDecimal("30.00"), facade.calcularValorAluguel("I1", retirada, devolucao));
    }

    @Test
    @DisplayName("buscarContrato: deve delegar quando id é válido")
    void buscarContrato_deveDelegar() {
        ContratoAluguel esperado = contrato("CT1", "ATIVO", LocalDate.of(2025, 1, 5), null, "40.00");
        when(contratoBusiness.buscar("CT1")).thenReturn(esperado);

        assertSame(esperado, facade.buscarContrato("CT1"));
    }

    @Test
    @DisplayName("consultarHistoricoCliente: deve delegar quando id é válido")
    void consultarHistoricoCliente_deveDelegar() {
        Map<String, ContratoAluguel> mapa = Map.of(
                "CT1", contrato("CT1", "ATIVO", LocalDate.of(2025, 1, 5), null, "40.00"));
        when(contratoBusiness.listarPorCliente("C1")).thenReturn(mapa);

        assertSame(mapa, facade.consultarHistoricoCliente("C1"));
    }

    @Test
    @DisplayName("item: cadastrar, buscar, listar e deletar delegam para itemBusiness")
    void item_deveDelegarOperacoesBasicas() {
        Map<String, Item> mapa = Map.of("I1", itemBase);
        when(itemBusiness.buscar("I1")).thenReturn(itemBase);
        when(itemBusiness.listar()).thenReturn(mapa);

        facade.cadastrarItem(itemBase);
        facade.deletarItem("I1");

        assertSame(itemBase, facade.buscarItem("I1"));
        assertSame(mapa, facade.listarItem());
        verify(itemBusiness).cadastrar(itemBase);
        verify(itemBusiness).deletar("I1");
    }

    @Test
    @DisplayName("item: listagens filtradas delegam para itemBusiness")
    void item_deveDelegarListagensFiltradas() {
        Categoria categoria = new Categoria("CAT1", "Ferramentas");
        Fornecedor fornecedor = new Fornecedor("F1", "Forn", "123", "999");
        Map<String, Item> porCategoria = Map.of("I1", itemBase);
        Map<String, Item> porStatus = Map.of("I2", itemBase);
        Map<String, Item> porFornecedor = Map.of("I3", itemBase);
        when(itemBusiness.listarPorCategoria(categoria)).thenReturn(porCategoria);
        when(itemBusiness.listarPorStatus("ALUGADO")).thenReturn(porStatus);
        when(itemBusiness.listarPorFornecedor(fornecedor)).thenReturn(porFornecedor);

        assertSame(porCategoria, facade.listarItemPorCategoria(categoria));
        assertSame(porStatus, facade.listarItemPorStatus("ALUGADO"));
        assertSame(porFornecedor, facade.listarItemPorFornecedor(fornecedor));
    }

    @Test
    @DisplayName("categoria: todas as operações delegam para categoriaBusiness")
    void categoria_deveDelegarOperacoes() {
        Categoria c = new Categoria("CAT1", "Ferramentas");
        Map<String, Categoria> mapa = Map.of("CAT1", c);
        when(categoriaBusiness.buscar("CAT1")).thenReturn(c);
        when(categoriaBusiness.listar()).thenReturn(mapa);

        facade.cadastrarCategoria(c);
        facade.atualizarCategoria(c);
        facade.deletarCategoria("CAT1");

        assertSame(c, facade.buscarCategoria("CAT1"));
        assertSame(mapa, facade.listarCategoria());
        verify(categoriaBusiness).cadastrar(c);
        verify(categoriaBusiness).atualizar(c);
        verify(categoriaBusiness).deletar("CAT1");
    }

    @Test
    @DisplayName("fornecedor: todas as operações delegam para fornecedorBusiness")
    void fornecedor_deveDelegarOperacoes() {
        Fornecedor f = new Fornecedor("F1", "Forn", "123", "999");
        Map<String, Fornecedor> mapa = Map.of("F1", f);
        when(fornecedorBusiness.buscar("F1")).thenReturn(f);
        when(fornecedorBusiness.listar()).thenReturn(mapa);

        facade.cadastrarFornecedor(f);
        facade.atualizarFornecedor(f);
        facade.deletarFornecedor("F1");

        assertSame(f, facade.buscarFornecedor("F1"));
        assertSame(mapa, facade.listarFornecedor());
        verify(fornecedorBusiness).cadastrar(f);
        verify(fornecedorBusiness).atualizar(f);
        verify(fornecedorBusiness).deletar("F1");
    }

    @Test
    @DisplayName("aplicarMulta: deve delegar quando contrato é válido")
    void aplicarMulta_deveDelegar() {
        ContratoAluguel c = contrato("CT1", "ENCERRADO", LocalDate.of(2025, 1, 5),
                LocalDate.of(2025, 1, 7), "40.00");

        facade.aplicarMulta(c);

        verify(multaBusiness).aplicar(c);
    }

    @Test
    @DisplayName("quitarMulta: deve delegar quando id é válido")
    void quitarMulta_deveDelegar() {
        facade.quitarMulta("1");

        verify(multaBusiness).quitar("1");
    }

    @Test
    @DisplayName("listarMulta e listarMultaPorCliente: devolvem o mapa do business")
    void listarMulta_deveDelegar() {
        Map<String, Multa> todas = Map.of("1", multa("1",
                contrato("CT1", "ENCERRADO", LocalDate.of(2025, 1, 5), LocalDate.of(2025, 1, 7), "40.00"),
                "PENDENTE"));
        when(multaBusiness.listar()).thenReturn(todas);
        when(multaBusiness.listarPorCliente("C1")).thenReturn(todas);

        assertSame(todas, facade.listarMulta());
        assertSame(todas, facade.listarMultaPorCliente("C1"));
    }

    @Test
    @DisplayName("deletarMulta: deve delegar quando id é válido")
    void deletarMulta_deveDelegar() {
        facade.deletarMulta("1");

        verify(multaBusiness).deletarMulta("1");
    }

    @Test
    @DisplayName("gerarRelatorioItensAlugados: marca só o contrato em atraso e totaliza")
    void gerarRelatorioItensAlugados_deveMarcarAtraso() {
        LocalDate hoje = LocalDate.now(FUSO);
        ContratoAluguel atrasado = contrato("CT-ATRASADO", "ATIVO", hoje.minusDays(2), null, "40.00");
        ContratoAluguel emDia = contrato("CT-EM-DIA", "ATIVO", hoje.plusDays(3), null, "60.00");
        when(contratoBusiness.listarAtivos()).thenReturn(Map.of(
                atrasado.getId(), atrasado,
                emDia.getId(), emDia));

        String relatorio = facade.gerarRelatorioItensAlugados();

        assertTrue(relatorio.contains("CT-ATRASADO"));
        assertTrue(relatorio.contains("CT-EM-DIA"));
        assertEquals(1, relatorio.split("\\*\\*\\* EM ATRASO \\*\\*\\*", -1).length - 1);
        assertTrue(relatorio.contains("Total alugados: 2 | Em atraso: 1"));
    }

    @Test
    @DisplayName("gerarRelatorioFaturamento: soma só encerrados e multas quitadas dentro do período")
    void gerarRelatorioFaturamento_deveSomarApenasPeriodo() {
        LocalDate inicio = LocalDate.of(2025, 1, 1);
        LocalDate fim = LocalDate.of(2025, 1, 31);
        LocalDate prev = LocalDate.of(2025, 1, 5);

        ContratoAluguel dentro = contrato("C-IN", "ENCERRADO", prev, LocalDate.of(2025, 1, 10), "100.00");
        ContratoAluguel limiteInicio = contrato("C-INI", "ENCERRADO", prev, inicio, "20.00");
        ContratoAluguel limiteFim = contrato("C-FIM", "ENCERRADO", prev, fim, "30.00");
        ContratoAluguel fora = contrato("C-OUT", "ENCERRADO", prev, LocalDate.of(2025, 2, 10), "50.00");
        ContratoAluguel ativo = contrato("C-ATIVO", "ATIVO", prev, null, "70.00");
        ContratoAluguel encerradoSemData = contrato("C-SEM", "ENCERRADO", prev, null, "80.00");

        when(contratoBusiness.listar()).thenReturn(Map.of(
                "C-IN", dentro, "C-INI", limiteInicio, "C-FIM", limiteFim,
                "C-OUT", fora, "C-ATIVO", ativo, "C-SEM", encerradoSemData));

        when(multaBusiness.listar()).thenReturn(Map.of(
                "1", multa("1", dentro, "QUITADA"),           // conta: 30.00
                "2", multa("2", dentro, "PENDENTE"),          // não conta: não quitada
                "3", multa("3", fora, "QUITADA"),             // não conta: fora do período
                "4", multa("4", ativo, "QUITADA")));          // não conta: sem devolução efetiva

        String relatorio = facade.gerarRelatorioFaturamento(inicio, fim);

        assertTrue(relatorio.contains(String.format("Receita com aluguéis : R$ %.2f", new BigDecimal("150.00"))));
        assertTrue(relatorio.contains(String.format("Receita com multas   : R$ %.2f", new BigDecimal("30.00"))));
        assertTrue(relatorio.contains(String.format("TOTAL                : R$ %.2f", new BigDecimal("180.00"))));
    }

    @Test
    @DisplayName("gerarRelatorioFaturamento: sem dados no período, tudo zerado")
    void gerarRelatorioFaturamento_deveZerarSemDados() {
        String relatorio = facade.gerarRelatorioFaturamento(
                LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 1));

        assertTrue(relatorio.contains(String.format("TOTAL                : R$ %.2f", BigDecimal.ZERO)));
    }
}
