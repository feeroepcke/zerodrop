package com.zerodrop.zerodrop.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "scores")
public class Score {

    @Id
    @Column(name = "customer_id")
    private String customerId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", insertable = false, updatable = false)
    private Client client;

    @Column(name = "score")
    private BigDecimal score;

    @Column(name = "posicao")
    private Integer position;

    @Column(name = "fator_dominante")
    private String dominantFactor;

    @Column(name = "fatores", columnDefinition = "text")
    private String factors;

    @Column(name = "acao_sugerida")
    private String suggestedAction;

    @Column(name = "fila")
    private String queue;

    @Column(name = "margem_anual")
    private BigDecimal annualMargin;

    @Column(name = "receita_risco")
    private BigDecimal revenueAtRisk;

    @Column(name = "lucro_esperado")
    private BigDecimal expectedProfit;

    @Column(name = "posicao_receita")
    private Integer revenuePosition;

    protected Score() {
    }

    public String getCustomerId() {
        return customerId;
    }

    public BigDecimal getScore() {
        return score;
    }

    public Integer getPosition() {
        return position;
    }

    public String getDominantFactor() {
        return dominantFactor;
    }

    public String getFactors() {
        return factors;
    }

    public String getSuggestedAction() {
        return suggestedAction;
    }

    public String getQueue() {
        return queue;
    }

    public BigDecimal getAnnualMargin() {
        return annualMargin;
    }

    public BigDecimal getRevenueAtRisk() {
        return revenueAtRisk;
    }

    public BigDecimal getExpectedProfit() {
        return expectedProfit;
    }

    public Integer getRevenuePosition() {
        return revenuePosition;
    }
}
