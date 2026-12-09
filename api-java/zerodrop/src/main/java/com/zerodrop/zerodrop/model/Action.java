package com.zerodrop.zerodrop.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;

@Entity
@Table(name = "acoes")
public class Action {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id", nullable = false)
    private String customerId;

    @Column(name = "tipo", nullable = false)
    private String tipo;

    @Column(name = "data", nullable = false)
    private OffsetDateTime data;

    @Column(name = "responsavel", nullable = false)
    private String responsavel;

    @Column(name = "resultado", nullable = false)
    private String resultado;

    @Column(name = "observacao", columnDefinition = "text")
    private String observacao;

    protected Action() {
    }

    public Action(
            String customerId,
            String tipo,
            OffsetDateTime data,
            String responsavel,
            String resultado,
            String observacao
    ) {
        this.customerId = customerId;
        this.tipo = tipo;
        this.data = data;
        this.responsavel = responsavel;
        this.resultado = resultado;
        this.observacao = observacao;
    }

    public Long getId() {
        return id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getTipo() {
        return tipo;
    }

    public OffsetDateTime getData() {
        return data;
    }

    public String getResponsavel() {
        return responsavel;
    }

    public String getResultado() {
        return resultado;
    }

    public String getObservacao() {
        return observacao;
    }

    public void atualizar(String resultado, String observacao) {
        if (resultado != null && !resultado.isBlank()) {
            this.resultado = resultado.trim();
        }
        if (observacao != null) {
            this.observacao = observacao.isBlank() ? null : observacao.trim();
        }
    }
}
