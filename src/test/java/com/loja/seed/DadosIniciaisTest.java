package com.loja.seed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.loja.model.Administrador;
import com.loja.model.Categoria;
import com.loja.model.Usuario;
import com.loja.repositories.CategoriaRepositoryFake;
import com.loja.repositories.UsuarioRepositoryFake;
import org.junit.jupiter.api.Test;

class DadosIniciaisTest {

    @Test
    void semeiaCategorias_quandoVazio() {
        CategoriaRepositoryFake repo = new CategoriaRepositoryFake();
        DadosIniciais.semearCategorias(repo);
        assertEquals(5, repo.listar().size());
    }

    @Test
    void naoSemeiaCategorias_quandoJaExistem() {
        CategoriaRepositoryFake repo = new CategoriaRepositoryFake();
        repo.salvar(new Categoria("X1", "Minha"));
        DadosIniciais.semearCategorias(repo);
        assertEquals(1, repo.listar().size());
    }

    @Test
    void criaAdministrador_quandoNaoHaNenhum() {
        UsuarioRepositoryFake repo = new UsuarioRepositoryFake();
        DadosIniciais.semearAdministrador(repo);

        Usuario admin = repo.buscarPorEmail("admin@loja.com");
        assertNotNull(admin);
        assertTrue(admin.isAtivo());
    }

    @Test
    void naoCriaAdministrador_quandoJaExiste() {
        UsuarioRepositoryFake repo = new UsuarioRepositoryFake();
        repo.salvar(new Administrador("ADM9", "Outro", "outro@loja.com", "Senha@123"));
        DadosIniciais.semearAdministrador(repo);
        assertEquals(1, repo.listar().size());
    }
}