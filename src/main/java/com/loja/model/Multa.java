
package com.loja.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "multas")
public class Multa {

    @Id
    @Column(name = "id", nullable = false, length = 50)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contrato_id")
    private ContratoAluguel contrato;

    @Column(name = "motivo")
    private String motivo;

    @Column(name = "valor_fixo", precision = 10, scale = 2)
    private BigDecimal valorFixo;

    @Column(name = "valor_diario", precision = 10, scale = 2)
    private BigDecimal valorDiario;

    @Column(name = "valor_total", precision = 10, scale = 2)
    private BigDecimal valorTotal;

    @Column(name = "dias_atraso")
    private int diasAtraso;

    @Column(name = "status")
    private String status;

    // Construtor obrigatório para o JPA
    public Multa() {
    }

    public Multa(
            String id,
            ContratoAluguel contrato,
            String motivo,
            BigDecimal valorFixo,
            BigDecimal valorDiario,
            int diasAtraso,
            String status) {

        this.id = id;
        this.contrato = contrato;
        this.motivo = motivo;
        this.valorFixo = valorFixo;
        this.valorDiario = valorDiario;
        this.diasAtraso = diasAtraso;
        this.status = status;

        BigDecimal totalDiario = valorDiario.multiply(
                BigDecimal.valueOf(diasAtraso)
        );

        this.valorTotal = valorFixo.add(totalDiario);
    }

    public String getId() {
        return id;
    }

    public ContratoAluguel getContrato() {
        return contrato;
    }

    public String getMotivo() {
        return motivo;
    }

    public BigDecimal getValorFixo() {
        return valorFixo;
    }

    public BigDecimal getValorDiario() {
        return valorDiario;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public int getDiasAtraso() {
        return diasAtraso;
    }

    public String getStatus() {
        return status;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setContrato(ContratoAluguel contrato) {
        this.contrato = contrato;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public void setValorFixo(BigDecimal valorFixo) {
        this.valorFixo = valorFixo;
    }

    public void setValorDiario(BigDecimal valorDiario) {
        this.valorDiario = valorDiario;
    }

    public void setValorTotal(BigDecimal valorTotal) {
        this.valorTotal = valorTotal;
    }

    public void setDiasAtraso(int diasAtraso) {
        this.diasAtraso = diasAtraso;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
