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
    private String action;

    @Column(name = "custo_contato")
    private BigDecimal contactCost;

    @Column(name = "custo_oferta")
    private BigDecimal offerCost;

    @Column(name = "taxa_salvamento")
    private BigDecimal saveRate;

    protected ActionCatalog() {
    }

    public String getAction() {
        return action;
    }

    public BigDecimal getContactCost() {
        return contactCost;
    }

    public BigDecimal getOfferCost() {
        return offerCost;
    }

    public BigDecimal getSaveRate() {
        return saveRate;
    }
}
