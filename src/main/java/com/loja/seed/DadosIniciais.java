package com.loja.seed;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.loja.model.Administrador;
import com.loja.model.Categoria;
import com.loja.repositories.interfaces.ICategoriaRepository;
import com.loja.repositories.interfaces.IUsuarioRepository;

public final class DadosIniciais {

    private static final Logger logger = LoggerFactory.getLogger(DadosIniciais.class);

    static final String ADMIN_LOGIN = "admin@loja.com";
    static final String ADMIN_SENHA = "Admin@123";

    private static final String[][] CATEGORIAS = {
            {"CAT001", "TELEVISAO"},
            {"CAT002", "FERRAMENTAS"},
            {"CAT003", "ELETRODOMESTICOS"},
            {"CAT004", "INFORMATICA"},
            {"CAT005", "EVENTOS"}
    };

    private DadosIniciais() {
    }

    public static void semear(ICategoriaRepository categorias, IUsuarioRepository usuarios) {
        semearCategorias(categorias);
        semearAdministrador(usuarios);
    }

    static void semearCategorias(ICategoriaRepository repo) {
        if (!repo.listar().isEmpty()) {
            return;
        }
        for (String[] c : CATEGORIAS) {
            repo.salvar(new Categoria(c[0], c[1]));
        }
    }

    static void semearAdministrador(IUsuarioRepository repo) {
        if (!repo.listar("ADMINISTRADOR").isEmpty()) {
            return;
        }
        Administrador admin = new Administrador("ADM001", "Administrador", ADMIN_LOGIN, ADMIN_SENHA);
        admin.setAtivo(true);
        repo.salvar(admin); // direto no repositório: o business exige um admin já logado
        logger.warn("Administrador padrão criado ({}). Troque a senha no primeiro acesso.", ADMIN_LOGIN);
    }
}