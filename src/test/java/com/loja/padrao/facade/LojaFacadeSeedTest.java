package com.loja.padrao.facade;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.loja.business.interfaces.ICategoriaBusiness;
import com.loja.business.interfaces.IContratoBusiness;
import com.loja.business.interfaces.IFornecedorBusiness;
import com.loja.business.interfaces.IItemBusiness;
import com.loja.business.interfaces.IMultaBusiness;
import com.loja.business.interfaces.IUsuarioBusiness;
import com.loja.model.Categoria;

class LojaFacadeSeedTest {

    private static final String INSERT =
            "INSERT INTO categorias (id, historico, nome) VALUES ('CAT001', 0, 'TELEVISAO')\n"
                    + "ON CONFLICT(id) DO NOTHING;";

    @TempDir
    Path tempDir;

    private String url;
    private ICategoriaBusiness categoriaBusiness;

    @BeforeEach
    void setUp() throws SQLException {
        url = "jdbc:sqlite:" + tempDir.resolve("seed.db").toAbsolutePath();
        categoriaBusiness = mock(ICategoriaBusiness.class); // listar() devolve mapa vazio por padrão

        try (Connection c = DriverManager.getConnection(url); Statement s = c.createStatement()) {
            s.execute("CREATE TABLE categorias (id TEXT PRIMARY KEY, historico INTEGER, nome TEXT)");
        }
    }

    private void criarFacade(Path seed) {
        LojaFacade.builder()
                .usuarioBusiness(mock(IUsuarioBusiness.class))
                .itemBusiness(mock(IItemBusiness.class))
                .categoriaBusiness(categoriaBusiness)
                .fornecedorBusiness(mock(IFornecedorBusiness.class))
                .contratoBusiness(mock(IContratoBusiness.class))
                .multaBusiness(mock(IMultaBusiness.class))
                .seedPath(seed)
                .jdbcUrl(url)
                .build();
    }

    private int contarCategorias() throws SQLException {
        try (Connection c = DriverManager.getConnection(url);
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM categorias")) {
            rs.next();
            return rs.getInt(1);
        }
    }

    @Test
    void deveCarregarSeedQuandoNaoHaCategorias_ignorandoComentarioEVazio() throws Exception {
        Path seed = tempDir.resolve("seed.sql");
        Files.writeString(seed, "-- comentario;\n" + INSERT + "\n");

        criarFacade(seed);

        assertEquals(1, contarCategorias());
    }

    @Test
    void naoDeveCarregarSeedQuandoJaExistemCategorias() throws Exception {
        Path seed = tempDir.resolve("seed.sql");
        Files.writeString(seed, INSERT);
        when(categoriaBusiness.listar()).thenReturn(Map.of("X", new Categoria("X", "x")));

        criarFacade(seed);

        assertEquals(0, contarCategorias());
    }

    @Test
    void naoDeveFalharQuandoArquivoSeedNaoExiste() throws Exception {
        assertDoesNotThrow(() -> criarFacade(tempDir.resolve("nao-existe.sql")));

        assertEquals(0, contarCategorias());
    }

    @Test
    void naoDeveFalharQuandoSqlDoSeedEhInvalido() throws IOException {
        Path seed = tempDir.resolve("seed.sql");
        Files.writeString(seed, "INSERT INTO tabela_que_nao_existe VALUES (1);");

        assertDoesNotThrow(() -> criarFacade(seed));
    }

    @Test
    void naoDeveFalharQuandoSeedNaoPodeSerLido() {
        // um diretório existe (Files.exists) mas readString lança IOException
        assertDoesNotThrow(() -> criarFacade(tempDir));
    }
}