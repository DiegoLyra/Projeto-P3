package com.loja.padrao.factory;

import com.loja.exceptions.UsuarioException;
import com.loja.model.Administrador;
import com.loja.model.Cliente;
import com.loja.model.Funcionario;
import com.loja.model.Usuario;

/**
 * Centraliza a criação de {@link Usuario} por perfil (Factory Method).
 * Quem precisa de um usuário informa o perfil e não conhece as subclasses concretas.
 */
public final class UsuarioFactory {

    public static final String CLIENTE = "CLIENTE";
    public static final String FUNCIONARIO = "FUNCIONARIO";
    public static final String ADMINISTRADOR = "ADMINISTRADOR";

    private UsuarioFactory() {
    }

    /**
     * Cria um usuário novo do perfil informado.
     *
     * @param cargo usado apenas para FUNCIONARIO (ignorado nos demais perfis)
     * @throws UsuarioException se o perfil for nulo ou desconhecido
     */
    public static Usuario criar(String perfil, String id, String nome, String login, String senha, String cargo) {
        Class<? extends Usuario> tipo = classePara(perfil);
        if (tipo == Funcionario.class) {
            return new Funcionario(id, nome, login, senha, cargo);
        }
        if (tipo == Administrador.class) {
            return new Administrador(id, nome, login, senha);
        }
        if (tipo == Cliente.class) {
            return new Cliente(id, nome, login, senha);
        }
        throw new UsuarioException("Perfil de usuário inválido: " + perfil);
    }

    /**
     * Cria uma cópia de {@code atual} (mesmo id, mesmo perfil e mesmo status ativo) com os dados novos.
     * Campos específicos de Administrador (nível de acesso e departamento) são preservados.
     */
    public static Usuario copiar(Usuario atual, String nome, String login, String senha, String cargo) {
        String id = atual.getId();
        Usuario copia;
        if (atual instanceof Funcionario) {
            copia = new Funcionario(id, nome, login, senha, cargo);
        } else if (atual instanceof Administrador a) {
            copia = new Administrador(id, nome, login, senha, a.getNivelAcesso(), a.getDepartamento());
        } else {
            copia = new Cliente(id, nome, login, senha);
        }
        copia.setAtivo(atual.isAtivo());
        return copia;
    }

    /**
     * Classe concreta correspondente ao perfil, ou {@code null} se o perfil for nulo/desconhecido.
     */
    public static Class<? extends Usuario> classePara(String perfil) {
        if (perfil == null) {
            return null;
        }
        switch (perfil.trim().toUpperCase()) {
            case ADMINISTRADOR:
                return Administrador.class;
            case FUNCIONARIO:
                return Funcionario.class;
            case CLIENTE:
                return Cliente.class;
            default:
                return null;
        }
    }
}