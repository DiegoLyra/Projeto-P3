package com.loja.repositories;

import com.loja.exceptions.CategoriaException;
import com.loja.model.Categoria;
import com.loja.repositories.jpa.JPAUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CategoriaPersistenciaJPATest {

    @TempDir
    Path tempDir;

    private String urlAnterior;
    private CategoriaPersistenciaJPA repo;

    @BeforeEach
    void setUp() {
        urlAnterior = System.getProperty("loja.db.url");
        JPAUtil.close();
        System.setProperty("loja.db.url",
                "jdbc:sqlite:" + tempDir.resolve("test.db").toAbsolutePath() + "?foreign_keys=true");
        repo = new CategoriaPersistenciaJPA();
    }

    @AfterEach
    void tearDown() {
        JPAUtil.close();
        if (urlAnterior == null) {
            System.clearProperty("loja.db.url");
        } else {
            System.setProperty("loja.db.url", urlAnterior);
        }
    }

    @Test
    void deveSalvarECarregarCategoria() {
        repo.salvar(new Categoria("cat1", "Categoria Teste"));

        Categoria resultado = repo.buscar("cat1");
        assertNotNull(resultado);
        assertEquals("CAT1", resultado.getId());
        assertEquals("Categoria Teste", resultado.getNome());
        assertFalse(resultado.hasHistorico());
    }

    @Test
    void deveNormalizarIdParaMaiusculas() {
        repo.salvar(new Categoria("cat1", "Categoria Teste"));

        assertNotNull(repo.buscar("CAT1"));
        assertNotNull(repo.buscar("cat1"));
        assertNotNull(repo.buscar("CaT1"));
    }

    @Test
    void naoDeveSalvarCategoriaComIdDuplicado() {
        repo.salvar(new Categoria("cat1", "Primeira"));
        Categoria duplicada = new Categoria("CAT1", "Segunda");

        assertThrows(CategoriaException.class, () -> repo.salvar(duplicada));
        assertEquals("Primeira", repo.buscar("cat1").getNome());
    }

    @Test
    void deveListarCategorias() {
        repo.salvar(new Categoria("cat1", "Categoria 1"));
        repo.salvar(new Categoria("cat2", "Categoria 2"));
        repo.salvar(new Categoria("cat3", "Categoria 3"));

        Map<String, Categoria> resultado = repo.listar();

        assertEquals(3, resultado.size());
        assertTrue(resultado.containsKey("CAT1"));
        assertTrue(resultado.containsKey("CAT2"));
        assertTrue(resultado.containsKey("CAT3"));
    }

    @Test
    void deveRetornarMapaVazioQuandoNaoHaCategorias() {
        assertTrue(repo.listar().isEmpty());
    }

    @Test
    void deveAtualizarCategoriaExistente() {
        repo.salvar(new Categoria("cat1", "Nome Antigo"));

        boolean resultado = repo.atualizar(new Categoria("cat1", "Nome Novo"));

        assertTrue(resultado);
        assertEquals("Nome Novo", repo.buscar("CAT1").getNome());
    }

    @Test
    void naoDeveAtualizarCategoriaInexistente() {
        assertFalse(repo.atualizar(new Categoria("inexistente", "Nome")));
    }

    @Test
    void deveDeletarCategoriaExistente() {
        repo.salvar(new Categoria("cat1", "Categoria Teste"));

        assertTrue(repo.deletar("cat1"));
        assertNull(repo.buscar("CAT1"));
    }

    @Test
    void naoDeveDeletarCategoriaInexistente() {
        assertFalse(repo.deletar("inexistente"));
    }

    @Test
    void deveManterDadosEntreInstancias() {
        repo.salvar(new Categoria("cat1", "Categoria Persistente"));

        Categoria resultado = new CategoriaPersistenciaJPA().buscar("CAT1");

        assertNotNull(resultado);
        assertEquals("Categoria Persistente", resultado.getNome());
    }

    @Test
    void deveBuscarRetornarNullParaIdInexistente() {
        assertNull(repo.buscar("nao-existe"));
    }

    @Test
    void deveAtualizarCampoHistorico() {
        repo.salvar(new Categoria("cat1", "Categoria Teste"));

        Categoria comHistorico = new Categoria("cat1", "Categoria Teste");
        comHistorico.setHistorico(true);
        repo.atualizar(comHistorico);

        assertTrue(repo.buscar("CAT1").hasHistorico());
    }

    @Test
    void salvarDeveCopiarHistoricoDaCategoriaOriginal() {
        Categoria categoria = new Categoria("cat1", "Com histórico");
        categoria.setHistorico(true);

        repo.salvar(categoria);

        assertTrue(repo.buscar("cat1").hasHistorico());
    }
}