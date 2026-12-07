package com.loja.ui;

import com.loja.business.CategoriaBusiness;
import com.loja.business.ContratoBusiness;
import com.loja.business.FornecedorBusiness;
import com.loja.business.ItemBusiness;
import com.loja.business.MultaBusiness;
import com.loja.business.UsuarioBusiness;
import com.loja.business.interfaces.ICategoriaBusiness;
import com.loja.business.interfaces.IContratoBusiness;
import com.loja.business.interfaces.IFornecedorBusiness;
import com.loja.business.interfaces.IItemBusiness;
import com.loja.business.interfaces.IMultaBusiness;
import com.loja.business.interfaces.IUsuarioBusiness;
import com.loja.padrao.facade.LojaFacade;
import com.loja.padrao.facade.interfaces.ILojaFacade;
import com.loja.padrao.strategy.PoliticaMultaPadrao;
import com.loja.padrao.strategy.PoliticaPrecoPadrao;
import com.loja.repositories.CategoriaPersistenciaJPA;
import com.loja.repositories.ContratoPersistenciaJPA;
import com.loja.repositories.FornecedorPersistenciaJPA;
import com.loja.repositories.ItemPersistenciaJPA;
import com.loja.repositories.MultaPersistenciaJPA;
import com.loja.repositories.UsuarioPersistenciaJPA;
import com.loja.repositories.interfaces.ICategoriaRepository;
import com.loja.repositories.interfaces.IContratoRepository;
import com.loja.repositories.interfaces.IFornecedorRepository;
import com.loja.repositories.interfaces.IItemRepository;
import com.loja.repositories.interfaces.IMultaRepository;
import com.loja.repositories.interfaces.IUsuarioRepository;
import com.loja.repositories.jpa.JPAUtil;
import com.loja.ui.navigation.Navigator;

import javafx.application.Application;
import javafx.stage.Stage;

import java.nio.file.Path;
import java.nio.file.Paths;

public class LojaApp extends Application {

    private static final Path SEED_PATH = Paths.get("dados", "categorias-seed.sql");
    private static final String JDBC_URL = "jdbc:sqlite:loja_aluga_tudo.db?foreign_keys=true";

    public static ILojaFacade montarFacade() {
        IUsuarioRepository usuarioRepo = new UsuarioPersistenciaJPA();
        IItemRepository itemRepo = new ItemPersistenciaJPA();
        ICategoriaRepository categoriaRepo = new CategoriaPersistenciaJPA();
        IFornecedorRepository fornecedorRepo = new FornecedorPersistenciaJPA();
        IContratoRepository contratoRepo = new ContratoPersistenciaJPA();
        IMultaRepository multaRepo = new MultaPersistenciaJPA();
        IUsuarioBusiness usuarioBusiness = new UsuarioBusiness(usuarioRepo);
        ICategoriaBusiness categoriaBusiness = new CategoriaBusiness(categoriaRepo);
        IFornecedorBusiness fornecedorBusiness = new FornecedorBusiness(fornecedorRepo);
        IItemBusiness itemBusiness = new ItemBusiness(itemRepo, categoriaRepo, fornecedorRepo);

        IContratoBusiness contratoBusiness = new ContratoBusiness(
                contratoRepo,
                itemBusiness,
                usuarioBusiness,
                new PoliticaPrecoPadrao()
        );

        IMultaBusiness multaBusiness = new MultaBusiness(
                multaRepo,
                new PoliticaMultaPadrao()
        );

        return LojaFacade.builder()
                .usuarioBusiness(usuarioBusiness)
                .itemBusiness(itemBusiness)
                .categoriaBusiness(categoriaBusiness)
                .fornecedorBusiness(fornecedorBusiness)
                .contratoBusiness(contratoBusiness)
                .multaBusiness(multaBusiness)
                .seedPath(SEED_PATH)
                .jdbcUrl(JDBC_URL)
                .seedDev(true)
                .build();
    }

    @Override
    public void start(Stage stage) {
        ILojaFacade facade = montarFacade();

        stage.setTitle("Loja que Aluga de um Tudo");

        new Navigator(stage, facade).showLogin();

        stage.show();
    }

    @Override
    public void stop() {
        JPAUtil.close();
    }
}