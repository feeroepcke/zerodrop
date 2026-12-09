package com.zerodrop.zerodrop.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "acao_catalogo")
public class ActionCatalog {

    @Id
    @Column(name = "acao")
    private String acao;

    @Column(name = "custo_contato")
    private BigDecimal custoContato;

    @Column(name = "custo_oferta")
    private BigDecimal custoOferta;

    @Column(name = "taxa_salvamento")
    private BigDecimal taxaSalvamento;

    protected ActionCatalog() {
    }

    public String getAcao() {
        return acao;
    }

    public BigDecimal getCustoContato() {
        return custoContato;
    }

    public BigDecimal getCustoOferta() {
        return custoOferta;
    }

    public BigDecimal getTaxaSalvamento() {
        return taxaSalvamento;
    }
}
