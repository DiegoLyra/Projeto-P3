package com.loja.padrao.factory;

import com.loja.exceptions.UsuarioException;
import com.loja.model.Administrador;
import com.loja.model.Cliente;
import com.loja.model.Funcionario;
import com.loja.model.Usuario;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UsuarioFactoryTest {

    @Test
    void criar_funcionario_usaCargo() {
        Usuario u = UsuarioFactory.criar("FUNCIONARIO", null, "Ana", "ana@x.com", "123456", "Caixa");

        Funcionario f = assertInstanceOf(Funcionario.class, u);
        assertEquals("Caixa", f.getCargo());
    }

    @Test
    void criar_administrador_usaPadroes() {
        Usuario u = UsuarioFactory.criar("administrador", null, "Bia", "bia@x.com", "123456", null);

        Administrador a = assertInstanceOf(Administrador.class, u);
        assertEquals(1, a.getNivelAcesso());
        assertEquals("Geral", a.getDepartamento());
    }

    @Test
    void criar_cliente() {
        Usuario u = UsuarioFactory.criar("CLIENTE", "USR001", "Caio", "caio@x.com", "123456", "ignorado");

        assertInstanceOf(Cliente.class, u);
        assertEquals("USR001", u.getId());
    }

    @Test
    void criar_perfilInvalido_lancaExcecao() {
        assertThrows(UsuarioException.class,
                () -> UsuarioFactory.criar("GERENTE", null, "X", "x@x.com", "123456", null));
        assertThrows(UsuarioException.class,
                () -> UsuarioFactory.criar(null, null, "X", "x@x.com", "123456", null));
    }

    @Test
    void copiar_administrador_preservaNivelDepartamentoIdEAtivo() {
        Administrador original = new Administrador("USR009", "Old", "old@x.com", "123456", 3, "TI");
        original.setAtivo(true);

        Usuario copia = UsuarioFactory.copiar(original, "Novo", "novo@x.com", "654321", null);

        Administrador a = assertInstanceOf(Administrador.class, copia);
        assertEquals("USR009", a.getId());
        assertEquals("Novo", a.getNome());
        assertEquals(3, a.getNivelAcesso());
        assertEquals("TI", a.getDepartamento());
        assertTrue(a.isAtivo());
    }

    @Test
    void copiar_funcionario_usaNovoCargo() {
        Funcionario original = new Funcionario("USR010", "Old", "old@x.com", "123456", "Caixa");

        Funcionario copia = assertInstanceOf(Funcionario.class,
                UsuarioFactory.copiar(original, "Novo", "novo@x.com", "654321", "Gerente"));

        assertEquals("Gerente", copia.getCargo());
    }

    @Test
    void classePara_desconhecido_retornaNull() {
        assertNull(UsuarioFactory.classePara("XYZ"));
        assertNull(UsuarioFactory.classePara(null));
        assertEquals(Cliente.class, UsuarioFactory.classePara(" cliente "));
    }
}