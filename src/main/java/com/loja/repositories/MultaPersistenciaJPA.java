package com.loja.repositories;

import com.loja.model.Cliente;
import com.loja.model.ContratoAluguel;
import com.loja.model.Multa;
import com.loja.repositories.interfaces.IMultaRepository;
import com.loja.repositories.jpa.JPAUtil;

import jakarta.persistence.EntityManager;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MultaPersistenciaJPA implements IMultaRepository {

    @Override
    public void salvar(Multa multa) {
        JPAUtil.write(em -> {
            if (multa.getId() == null) {
                multa.setId(gerarProximoId(em));
            }

            multa.setId(multa.getId().toUpperCase());

            if (multa.getContrato() != null) {
                multa.setContrato(obterContratoGerenciado(em, multa.getContrato()));
            }

            Multa salva = em.merge(multa);
            multa.setId(salva.getId());
            return salva;
        });
    }

    @Override
    public Multa buscar(String id) {
        if (id == null) {
            return null;
        }

        return JPAUtil.read(em -> em.createQuery(
                "SELECT m FROM Multa m " +
                "LEFT JOIN FETCH m.contrato c " +
                "LEFT JOIN FETCH c.cliente " +
                "WHERE m.id = :id",
                Multa.class)
                .setParameter("id", id.toUpperCase())
                .getResultStream()
                .findFirst()
                .orElse(null));
    }

    @Override
    public Map<String, Multa> listar() {
        return JPAUtil.read(em -> {
            List<Multa> lista = em.createQuery(
                    "SELECT m FROM Multa m " +
                    "LEFT JOIN FETCH m.contrato c " +
                    "LEFT JOIN FETCH c.cliente",
                    Multa.class)
                    .getResultList();

            return Collections.unmodifiableMap(paraMapa(lista));
        });
    }

    @Override
    public Map<String, Multa> listar(Cliente cliente) {
        if (cliente == null || cliente.getId() == null) {
            return Collections.emptyMap();
        }

        return JPAUtil.read(em -> {
            List<Multa> lista = em.createQuery(
                    "SELECT m FROM Multa m " +
                    "JOIN FETCH m.contrato c " +
                    "JOIN FETCH c.cliente cl " +
                    "WHERE cl.id = :clienteId",
                    Multa.class)
                    .setParameter("clienteId", cliente.getId())
                    .getResultList();

            return paraMapa(lista);
        });
    }

    @Override
    public Map<String, Multa> listar(String status) {
        if (status == null) {
            return Collections.emptyMap();
        }

        return JPAUtil.read(em -> {
            List<Multa> lista = em.createQuery(
                    "SELECT m FROM Multa m " +
                    "LEFT JOIN FETCH m.contrato c " +
                    "LEFT JOIN FETCH c.cliente " +
                    "WHERE LOWER(m.status) = LOWER(:status)",
                    Multa.class)
                    .setParameter("status", status)
                    .getResultList();

            return paraMapa(lista);
        });
    }

    @Override
    public boolean atualizar(Multa multa) {
        if (multa == null || multa.getId() == null) {
            return false;
        }

        return JPAUtil.write(em -> {
            String id = multa.getId().toUpperCase();

            Multa existente = em.find(Multa.class, id);

            if (existente == null) {
                return false;
            }

            existente.setContrato(
                    multa.getContrato() == null
                            ? null
                            : obterContratoGerenciado(em, multa.getContrato()));

            existente.setMotivo(multa.getMotivo());
            existente.setValorFixo(multa.getValorFixo());
            existente.setValorDiario(multa.getValorDiario());
            existente.setValorTotal(multa.getValorTotal());
            existente.setDiasAtraso(multa.getDiasAtraso());
            existente.setStatus(multa.getStatus());

            return true;
        });
    }

    @Override
    public boolean deletar(String id) {
        if (id == null) {
            return false;
        }

        return JPAUtil.write(em -> {
            Multa multa = em.find(Multa.class, id.toUpperCase());

            if (multa == null) {
                return false;
            }

            em.remove(multa);
            return true;
        });
    }

    private String gerarProximoId(EntityManager em) {
        List<String> ids = em.createQuery(
                "SELECT m.id FROM Multa m",
                String.class)
                .getResultList();

        long maiorId = 0;

        for (String id : ids) {
            if (id != null && id.matches("\\d+")) {
                long idNumerico = Long.parseLong(id);

                if (idNumerico > maiorId) {
                    maiorId = idNumerico;
                }
            }
        }

        return String.valueOf(maiorId + 1);
    }

    private ContratoAluguel obterContratoGerenciado(
            EntityManager em, ContratoAluguel contrato) {

        if (contrato == null || contrato.getId() == null) {
            return null;
        }

        return em.getReference(ContratoAluguel.class, contrato.getId());
    }

    private Map<String, Multa> paraMapa(List<Multa> multas) {
        Map<String, Multa> mapa = new LinkedHashMap<>();

        for (Multa multa : multas) {
            mapa.put(multa.getId(), multa);
        }

        return mapa;
    }
}
