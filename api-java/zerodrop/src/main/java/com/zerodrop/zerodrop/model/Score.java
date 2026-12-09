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
    private Integer posicao;

    @Column(name = "fator_dominante")
    private String fatorDominante;

    @Column(name = "fatores", columnDefinition = "text")
    private String fatores;

    @Column(name = "acao_sugerida")
    private String acaoSugerida;

    @Column(name = "fila")
    private String fila;

    @Column(name = "margem_anual")
    private BigDecimal margemAnual;

    @Column(name = "receita_risco")
    private BigDecimal receitaRisco;

    @Column(name = "lucro_esperado")
    private BigDecimal lucroEsperado;

    @Column(name = "posicao_receita")
    private Integer posicaoReceita;

    protected Score() {
    }

    public String getCustomerId() {
        return customerId;
    }

    public BigDecimal getScore() {
        return score;
    }

    public Integer getPosicao() {
        return posicao;
    }

    public String getFatorDominante() {
        return fatorDominante;
    }

    public String getFatores() {
        return fatores;
    }

    public String getAcaoSugerida() {
        return acaoSugerida;
    }

    public String getFila() {
        return fila;
    }

    public BigDecimal getMargemAnual() {
        return margemAnual;
    }

    public BigDecimal getReceitaRisco() {
        return receitaRisco;
    }

    public BigDecimal getLucroEsperado() {
        return lucroEsperado;
    }

    public Integer getPosicaoReceita() {
        return posicaoReceita;
    }
}
