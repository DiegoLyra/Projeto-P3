package com.loja.padrao.facade;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.loja.business.interfaces.ICategoriaBusiness;
import com.loja.business.interfaces.IContratoBusiness;
import com.loja.business.interfaces.IFornecedorBusiness;
import com.loja.business.interfaces.IItemBusiness;
import com.loja.business.interfaces.IMultaBusiness;
import com.loja.business.interfaces.IUsuarioBusiness;
import com.loja.exceptions.ItemException;
import com.loja.model.Administrador;
import com.loja.model.Categoria;
import com.loja.model.Cliente;
import com.loja.model.ContratoAluguel;
import com.loja.model.Fornecedor;
import com.loja.model.Funcionario;
import com.loja.model.Item;
import com.loja.model.Multa;
import com.loja.model.Usuario;
import com.loja.padrao.facade.interfaces.ILojaFacade;

public class LojaFacade implements ILojaFacade {

    private static final Logger logger =
            LoggerFactory.getLogger(LojaFacade.class);

    private static final Path SEED_PADRAO = Path.of("dados", "categorias-seed.sql");
    private static final Path SEED_USUARIOS_DEV = Path.of("dados", "usuarios-seed.sql");
    private static final String URL_PADRAO = "jdbc:sqlite:loja_aluga_tudo.db?foreign_keys=true";

    private final IUsuarioBusiness usuarioBusiness;
    private final IItemBusiness itemBusiness;
    private final ICategoriaBusiness categoriaBusiness;
    private final IFornecedorBusiness fornecedorBusiness;
    private final IContratoBusiness contratoBusiness;
    private final IMultaBusiness multaBusiness;

    private LojaFacade(Builder builder) {
        this.usuarioBusiness = builder.usuarioBusiness;
        this.itemBusiness = builder.itemBusiness;
        this.categoriaBusiness = builder.categoriaBusiness;
        this.fornecedorBusiness = builder.fornecedorBusiness;
        this.contratoBusiness = builder.contratoBusiness;
        this.multaBusiness = builder.multaBusiness;

        if (categoriaBusiness.listar().isEmpty()) {
            executarSeed(builder.seedPath, builder.jdbcUrl);
        }
        if (builder.seedDev || seedDevAtivo()) {
            executarSeed(SEED_USUARIOS_DEV, builder.jdbcUrl);
        }
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private IUsuarioBusiness usuarioBusiness;
        private IItemBusiness itemBusiness;
        private ICategoriaBusiness categoriaBusiness;
        private IFornecedorBusiness fornecedorBusiness;
        private IContratoBusiness contratoBusiness;
        private IMultaBusiness multaBusiness;
        private Path seedPath = SEED_PADRAO;
        private String jdbcUrl = URL_PADRAO;
        private boolean seedDev;

        public Builder usuarioBusiness(IUsuarioBusiness usuarioBusiness) {
            this.usuarioBusiness = usuarioBusiness;
            return this;
        }

        public Builder itemBusiness(IItemBusiness itemBusiness) {
            this.itemBusiness = itemBusiness;
            return this;
        }

        public Builder categoriaBusiness(ICategoriaBusiness categoriaBusiness) {
            this.categoriaBusiness = categoriaBusiness;
            return this;
        }

        public Builder fornecedorBusiness(IFornecedorBusiness fornecedorBusiness) {
            this.fornecedorBusiness = fornecedorBusiness;
            return this;
        }

        public Builder contratoBusiness(IContratoBusiness contratoBusiness) {
            this.contratoBusiness = contratoBusiness;
            return this;
        }

        public Builder multaBusiness(IMultaBusiness multaBusiness) {
            this.multaBusiness = multaBusiness;
            return this;
        }

        public Builder seedPath(Path seedPath) {
            this.seedPath = seedPath;
            return this;
        }

        public Builder jdbcUrl(String jdbcUrl) {
            this.jdbcUrl = jdbcUrl;
            return this;
        }

        public Builder seedDev(boolean seedDev) {
            this.seedDev = seedDev;
            return this;
        }

        public LojaFacade build() {
            return new LojaFacade(this);
        }
    }

    /* =========================================================================
       SEED
       ========================================================================= */

    private static boolean seedDevAtivo() {
        return Boolean.getBoolean("loja.dev.seed")
                || "true".equalsIgnoreCase(System.getenv("LOJA_DEV_SEED"));
    }

    void executarSeed(Path seedPath, String jdbcUrl) {

        if (!Files.exists(seedPath)) {
            logger.warn(
                    "Arquivo seed não encontrado em: {}",
                    seedPath.toAbsolutePath()
            );
            return;
        }

        try {
            String sql = Files.readString(seedPath, StandardCharsets.UTF_8);

            try (Connection conn = DriverManager.getConnection(jdbcUrl);
                 Statement stmt = conn.createStatement()) {

                for (String comando : sql.split(";")) {

                    String limpo = comando.trim();

                    if (!limpo.isEmpty() && !limpo.startsWith("--")) {
                        stmt.execute(limpo);
                    }
                }
            }

            logger.info("Seed carregado com sucesso de {}", seedPath);

        } catch (IOException | SQLException e) {
            logger.error("Erro ao executar seed {}: {}", seedPath, e.getMessage(), e);
        }
    }

    /* =========================================================================
       1. RELATÓRIOS
       ========================================================================= */

    @Override
    public String gerarRelatorioItensAlugados() {

        Map<String, ContratoAluguel> ativos =
                contratoBusiness.listarAtivos();

        if (ativos.isEmpty()) {
            return "Nenhum item alugado no momento.";
        }

        LocalDate hoje =
                LocalDate.now(ZoneId.of("America/Recife"));

        StringBuilder relatorio = new StringBuilder();

        relatorio.append("=== ITENS ALUGADOS: ")
                .append(hoje)
                .append(" ===\n\n");

        for (ContratoAluguel c : ativos.values()) {
            relatorio.append(formatarLinhaContrato(c, hoje));
        }

        long atrasados = ativos.values().stream()
                .filter(c -> hoje.isAfter(c.getDataPrevDevolucao()))
                .count();

        relatorio.append(
                "Total alugados: %d | Em atraso: %d%n"
                        .formatted(ativos.size(), atrasados)
        );

        return relatorio.toString();
    }

    private String formatarLinhaContrato(
            ContratoAluguel c,
            LocalDate hoje) {

        boolean emAtraso =
                hoje.isAfter(c.getDataPrevDevolucao());

        String tagAtraso =
                emAtraso ? "   *** EM ATRASO ***" : "";

        return """
                Contrato : %s
                Item     : %s
                Cliente  : %s
                Retirada : %s
                Prev Dev.: %s%s

                """.formatted(
                c.getId(),
                c.getItem().getNome(),
                c.getCliente().getNome(),
                c.getDataRetirada(),
                c.getDataPrevDevolucao(),
                tagAtraso
        );
    }

    @Override
    public String gerarRelatorioFaturamento(
            LocalDate inicio,
            LocalDate fim) {

        if (inicio == null || fim == null || inicio.isAfter(fim)) {
            throw new IllegalArgumentException(
                    "Datas inválidas para geração de relatório de faturamento."
            );
        }

        BigDecimal totalAlugueis =
                contratoBusiness.listar().values().stream()
                        .filter(c ->
                                c.getStatus().equalsIgnoreCase("ENCERRADO")
                                        && c.getDataEfetivaDevolucao() != null
                                        && !c.getDataEfetivaDevolucao().isBefore(inicio)
                                        && !c.getDataEfetivaDevolucao().isAfter(fim)
                        )
                        .map(ContratoAluguel::getValorTotal)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalMultas =
                multaBusiness.listar().values().stream()
                        .filter(m ->
                                m.getStatus().equalsIgnoreCase("QUITADA")
                                        && m.getContrato().getDataEfetivaDevolucao() != null
                                        && !m.getContrato().getDataEfetivaDevolucao().isBefore(inicio)
                                        && !m.getContrato().getDataEfetivaDevolucao().isAfter(fim)
                        )
                        .map(Multa::getValorTotal)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

        return """
                === RELATÓRIO DE FATURAMENTO ===
                Período: %s a %s

                Receita com aluguéis : R$ %.2f
                Receita com multas   : R$ %.2f
                TOTAL                : R$ %.2f
                """.formatted(
                inicio,
                fim,
                totalAlugueis,
                totalMultas,
                totalAlugueis.add(totalMultas)
        );
    }

    /* =========================================================================
       2. USUÁRIO (CLIENTE / FUNCIONÁRIO / ADM)
       ========================================================================= */

    @Override
    public void cadastrarCliente(Cliente cliente) {

        if (cliente == null) {
            throw new IllegalArgumentException(
                    "Não é possível cadastrar um cliente nulo."
            );
        }

        usuarioBusiness.cadastrar(cliente);
    }

    @Override
    public Cliente cadastrarCliente(
            String nome,
            String email,
            String senha) {

        return usuarioBusiness.cadastrarCliente(nome, email, senha);
    }

    @Override
    public void cadastrarFuncionario(Funcionario funcionario) {

        if (funcionario == null) {
            throw new IllegalArgumentException(
                    "Não é possível cadastrar um funcionário nulo"
            );
        }

        usuarioBusiness.cadastrar(funcionario);
    }

    @Override
    public void cadastrarAdm(Administrador adm) {

        if (adm == null) {
            throw new IllegalArgumentException(
                    "Não é possível cadastrar um administrador nulo"
            );
        }

        usuarioBusiness.cadastrar(adm);
    }

    @Override
    public Usuario buscarUsuario(String id) {

        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID inválido");
        }

        return usuarioBusiness.buscarPorId(id);
    }

    @Override
    public Usuario autenticarUsuario(
            String email,
            String senha) {

        if (email == null || senha == null) {
            throw new IllegalArgumentException(
                    "Email ou senha não podem ser nulas"
            );
        }

        return usuarioBusiness.autenticar(email, senha);
    }

    @Override
    public Map<String, Usuario> listarUsuario() {
        return usuarioBusiness.listar();
    }

    @Override
    public Map<String, Usuario> listarUsuarioPorPerfil(String perfil) {

        if (perfil == null || perfil.trim().isEmpty()) {
            throw new IllegalArgumentException("Perfil inválido");
        }

        return usuarioBusiness.listarPorPerfil(perfil);
    }

    @Override
    public void atualizarUsuario(String id, Usuario usuario) {

        if (usuario == null) {
            throw new IllegalArgumentException(
                    "Não é possível atualizar um usuário nulo"
            );
        }

        if (id == null || !id.equalsIgnoreCase(usuario.getId())) {
            throw new IllegalArgumentException(
                    "O ID informado não corresponde ao usuário a atualizar."
            );
        }

        usuarioBusiness.atualizar(usuario);
    }

    @Override
    public void encerrarSessao() {
        usuarioBusiness.encerrarSessao();
    }

    @Override
    public void desativarUsuario(String id) {

        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID inválido");
        }

        usuarioBusiness.desativar(id);
    }

    /* =========================================================================
       3. CONTRATO (ALUGUEL / DEVOLUÇÃO)
       ========================================================================= */

    @Override
    public ContratoAluguel registrarAluguel(
            String clienteId,
            String itemId,
            LocalDate dataRetirada,
            LocalDate dataPrevDevolucao) {

        return contratoBusiness.registrarAluguel(
                clienteId,
                itemId,
                dataRetirada,
                dataPrevDevolucao
        );
    }

    @Override
    public BigDecimal calcularValorAluguel(String itemId, LocalDate retirada, LocalDate devolucao) {
        return contratoBusiness.calcularValor(itemId, retirada, devolucao);
    }

    @Override
    public ContratoAluguel buscarContrato(String id) {

        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "ID de contrato inválido."
            );
        }

        return contratoBusiness.buscar(id);
    }

    @Override
    public ContratoAluguel processarDevolucao(String contratoId) {

        if (contratoId == null || contratoId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "ID inválido para processar devolução."
            );
        }

        ContratoAluguel contrato =
                contratoBusiness.processarDevolucao(contratoId);

        if (multaBusiness.calcularAtraso(contrato)
                .compareTo(BigDecimal.ZERO) > 0) {

            multaBusiness.aplicar(contrato);
        }

        return contrato;
    }

    @Override
    public Map<String, ContratoAluguel> listarContratosAtivos() {
        return contratoBusiness.listarAtivos();
    }

    @Override
    public Map<String, ContratoAluguel> consultarHistoricoCliente(
            String clienteId) {

        if (clienteId == null || clienteId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "ID de cliente inválido para busca de histórico."
            );
        }

        return contratoBusiness.listarPorCliente(clienteId);
    }

    /* =========================================================================
       4. ITEM
       ========================================================================= */

    @Override
    public void cadastrarItem(Item i) {
        itemBusiness.cadastrar(i);
    }

    @Override
    public Item buscarItem(String id) {
        return itemBusiness.buscar(id);
    }

    @Override
    public Map<String, Item> listarItem() {
        return itemBusiness.listar();
    }

    @Override
    public Map<String, Item> listarItensDisponiveis() {
        return itemBusiness.listarPorStatus("DISPONIVEL");
    }

    @Override
    public Map<String, Item> listarItemPorCategoria(Categoria categoria) {
        return itemBusiness.listarPorCategoria(categoria);
    }

    @Override
    public Map<String, Item> listarItemPorStatus(String status) {
        return itemBusiness.listarPorStatus(status);
    }

    @Override
    public Map<String, Item> listarItemPorFornecedor(Fornecedor fornecedor) {
        return itemBusiness.listarPorFornecedor(fornecedor);
    }

    @Override
    public void atualizarItem(Item item) {

        Item existente = itemBusiness.buscar(item.getId());

        if (!existente.getStatus().equals(item.getStatus())) {
            throw new ItemException(
                    "Status do item só pode ser alterado através de aluguel ou devolução."
            );
        }

        itemBusiness.atualizar(item);
    }

    @Override
    public void deletarItem(String id) {
        itemBusiness.deletar(id);
    }

    /* =========================================================================
       5. CATEGORIA
       ========================================================================= */

    @Override
    public void cadastrarCategoria(Categoria c) {
        categoriaBusiness.cadastrar(c);
    }

    @Override
    public Categoria buscarCategoria(String id) {
        return categoriaBusiness.buscar(id);
    }

    @Override
    public void atualizarCategoria(Categoria categoria) {
        categoriaBusiness.atualizar(categoria);
    }

    @Override
    public Map<String, Categoria> listarCategoria() {
        return categoriaBusiness.listar();
    }

    @Override
    public void deletarCategoria(String id) {
        categoriaBusiness.deletar(id);
    }

    /* =========================================================================
       6. FORNECEDOR
       ========================================================================= */

    @Override
    public void cadastrarFornecedor(Fornecedor f) {
        fornecedorBusiness.cadastrar(f);
    }

    @Override
    public Fornecedor buscarFornecedor(String id) {
        return fornecedorBusiness.buscar(id);
    }

    @Override
    public void atualizarFornecedor(Fornecedor fornecedor) {
        fornecedorBusiness.atualizar(fornecedor);
    }

    @Override
    public Map<String, Fornecedor> listarFornecedor() {
        return fornecedorBusiness.listar();
    }

    @Override
    public void deletarFornecedor(String id) {
        fornecedorBusiness.deletar(id);
    }

    /* =========================================================================
       7. MULTA
       ========================================================================= */

    @Override
    public void aplicarMulta(ContratoAluguel contrato) {

        if (contrato == null) {
            throw new IllegalArgumentException(
                    "Não é possível aplicar multa sobre um contrato nulo."
            );
        }

        multaBusiness.aplicar(contrato);
    }

    @Override
    public void quitarMulta(String multaId) {

        if (multaId == null || multaId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "ID inválido para quitação de multa."
            );
        }

        multaBusiness.quitar(multaId);
    }

    @Override
    public boolean possuiMultaPendente(String clienteId) {

        if (clienteId == null || clienteId.trim().isEmpty()) {
            return false;
        }

        return multaBusiness.possuiMultaPendente(clienteId);
    }

    @Override
    public Map<String, Multa> listarMultaPorCliente(String clienteId) {

        if (clienteId == null || clienteId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "ID de cliente inválido."
            );
        }

        return multaBusiness.listarPorCliente(clienteId);
    }

    @Override
    public Map<String, Multa> listarMulta() {
        return multaBusiness.listar();
    }

    @Override
    public void deletarMulta(String id) {

        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "ID inválido para deleção de multa."
            );
        }

        multaBusiness.deletarMulta(id);
    }
}