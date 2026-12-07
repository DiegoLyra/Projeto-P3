package com.loja.repositories;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ExtensionContext.Namespace;

import com.loja.repositories.jpa.JPAUtil;

public class BancoIsoladoExtension implements BeforeAllCallback, AfterAllCallback {

    private static final String PROPRIEDADE = "loja.db.url";
    private static final Namespace NS = Namespace.create(BancoIsoladoExtension.class);

    private record Estado(String urlAnterior, Path arquivo) {
    }

    @Override
    public void beforeAll(ExtensionContext ctx) throws IOException {
        Path arquivo = Files.createTempFile("loja-teste-", ".db");
        ctx.getStore(NS).put("estado", new Estado(System.getProperty(PROPRIEDADE), arquivo));

        JPAUtil.close();
        System.setProperty(PROPRIEDADE, "jdbc:sqlite:" + arquivo.toAbsolutePath() + "?foreign_keys=true");
    }

    @Override
    public void afterAll(ExtensionContext ctx) throws IOException {
        JPAUtil.close();
        Estado estado = ctx.getStore(NS).get("estado", Estado.class);

        if (estado.urlAnterior() == null) {
            System.clearProperty(PROPRIEDADE);
        } else {
            System.setProperty(PROPRIEDADE, estado.urlAnterior());
        }
        Files.deleteIfExists(estado.arquivo());
    }
}