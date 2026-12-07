package com.loja.repositories.jpa;

import com.loja.exceptions.CategoriaException;
import com.loja.exceptions.ItemException;
import com.loja.exceptions.PersistenciaException;
import com.loja.model.Categoria;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class JPAUtilTest {

    @TempDir
    Path tempDir;

    private String urlAnterior;

    @BeforeEach
    void setUp() {
        urlAnterior = System.getProperty("loja.db.url");
        JPAUtil.close();
        System.setProperty("loja.db.url",
                "jdbc:sqlite:" + tempDir.resolve("jpautil.db").toAbsolutePath() + "?foreign_keys=true");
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

    // ---------------------------- write ----------------------------

    @Test
    void write_deveRetornarOValorDoTrabalhoEPersistir() {
        String retorno = JPAUtil.write(em -> {
            em.persist(new Categoria("W1", "Persistida"));
            return "ok";
        });

        assertEquals("ok", retorno);
        Categoria salva = JPAUtil.read(em -> em.find(Categoria.class, "W1"));
        assertNotNull(salva);
        assertEquals("Persistida", salva.getNome());
    }

    @Test
    void write_devePropagarExcecaoDeDominioSemEncapsular() {
        CategoriaException original = new CategoriaException("erro de dominio");

        CategoriaException lancada = assertThrows(CategoriaException.class,
                () -> JPAUtil.write(em -> {
                    throw original;
                }));

        assertSame(original, lancada);
    }

    @Test
    void write_deveEncapsularExcecaoGenericaEmPersistenciaException() {
        IllegalStateException causa = new IllegalStateException("falha");

        PersistenciaException lancada = assertThrows(PersistenciaException.class,
                () -> JPAUtil.write(em -> {
                    throw causa;
                }));

        assertEquals("Erro na operacao JPA.", lancada.getMessage());
        assertSame(causa, lancada.getCause());
    }

    @Test
    void write_deveEncapsularPersistenciaExceptionPoisEstaNaoEhDeDominio() {
        PersistenciaException interna = new PersistenciaException("interna");

        PersistenciaException lancada = assertThrows(PersistenciaException.class,
                () -> JPAUtil.write(em -> {
                    throw interna;
                }));

        assertNotSame(interna, lancada);
        assertSame(interna, lancada.getCause());
    }

    @Test
    void write_deveFazerRollbackQuandoOTrabalhoFalhaAposPersistir() {
        assertThrows(CategoriaException.class, () -> JPAUtil.write(em -> {
            em.persist(new Categoria("R1", "Nao deve ficar"));
            throw new CategoriaException("aborta");
        }));

        assertNull(JPAUtil.read(em -> em.find(Categoria.class, "R1")));
    }

    @Test
    void write_deveEncapsularFalhaNoCommitQuandoATransacaoJaNaoEstaAtiva() {
        JPAUtil.write(em -> {
            em.persist(new Categoria("D1", "Original"));
            return null;
        });

        // Mesmo id: o INSERT falha no commit e o Hibernate já desfaz a transação
        PersistenciaException lancada = assertThrows(PersistenciaException.class,
                () -> JPAUtil.write(em -> {
                    em.persist(new Categoria("D1", "Duplicada"));
                    return null;
                }));

        assertNotNull(lancada.getCause());
        assertEquals("Original", JPAUtil.read(em -> em.find(Categoria.class, "D1")).getNome());
    }

    // ----------------------------- read -----------------------------

    @Test
    void read_deveRetornarOValorDoTrabalho() {
        String resultado = JPAUtil.read(em -> "valor");
        assertEquals("valor", resultado);
    }

    @Test
    void read_devePropagarExcecaoDeDominio() {
        ItemException original = new ItemException("erro de dominio");

        ItemException lancada = assertThrows(ItemException.class,
                () -> JPAUtil.read(em -> {
                    throw original;
                }));

        assertSame(original, lancada);
    }

    @Test
    void read_deveEncapsularExcecaoGenerica() {
        RuntimeException causa = new RuntimeException("falha");

        PersistenciaException lancada = assertThrows(PersistenciaException.class,
                () -> JPAUtil.read(em -> {
                    throw causa;
                }));

        assertSame(causa, lancada.getCause());
    }

    @Test
    void read_deveEncapsularErroRealDeConsulta() {
        assertThrows(PersistenciaException.class,
                () -> JPAUtil.read(em -> em.createNativeQuery("SELECT * FROM tabela_que_nao_existe")
                        .getResultList()));
    }

    @Test
    void read_deveFecharOEntityManagerMesmoComErro() {
        EntityManager[] capturado = new EntityManager[1];

        assertThrows(PersistenciaException.class, () -> JPAUtil.read(em -> {
            capturado[0] = em;
            throw new RuntimeException("falha");
        }));

        assertFalse(capturado[0].isOpen());
    }

    // ------------------------ getEntityManager ------------------------

    @Test
    void getEntityManager_deveDevolverEntityManagersAbertosEIndependentes() {
        EntityManager em1 = JPAUtil.getEntityManager();
        EntityManager em2 = JPAUtil.getEntityManager();
        try {
            assertTrue(em1.isOpen());
            assertTrue(em2.isOpen());
            assertNotSame(em1, em2);
        } finally {
            em1.close();
            em2.close();
        }
    }

    // ------------------------------ close ------------------------------

    @Test
    void close_deveSerIdempotente() {
        JPAUtil.getEntityManager().close();

        assertDoesNotThrow(() -> {
            JPAUtil.close();
            JPAUtil.close();
        });
    }

    @Test
    void close_deveSerSeguroSemFactoryCriada() {
        JPAUtil.close();

        assertDoesNotThrow(JPAUtil::close);
    }

    @Test
    void close_devePermitirReabrirEManterOsDados() {
        JPAUtil.write(em -> {
            em.persist(new Categoria("P1", "Persistente"));
            return null;
        });

        JPAUtil.close();

        Categoria recarregada = JPAUtil.read(em -> em.find(Categoria.class, "P1"));
        assertNotNull(recarregada);
        assertEquals("Persistente", recarregada.getNome());
    }
}