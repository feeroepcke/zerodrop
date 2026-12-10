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
    private String type;

    @Column(name = "data", nullable = false)
    private OffsetDateTime date;

    @Column(name = "responsavel", nullable = false)
    private String owner;

    @Column(name = "resultado", nullable = false)
    private String outcome;

    @Column(name = "observacao", columnDefinition = "text")
    private String notes;

    protected Action() {
    }

    public Action(
            String customerId,
            String type,
            OffsetDateTime date,
            String owner,
            String outcome,
            String notes
    ) {
        this.customerId = customerId;
        this.type = type;
        this.date = date;
        this.owner = owner;
        this.outcome = outcome;
        this.notes = notes;
    }

    public Long getId() {
        return id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getType() {
        return type;
    }

    public OffsetDateTime getDate() {
        return date;
    }

    public String getOwner() {
        return owner;
    }

    public String getOutcome() {
        return outcome;
    }

    public String getNotes() {
        return notes;
    }

    public void update(String outcome, String notes) {
        if (outcome != null && !outcome.isBlank()) {
            this.outcome = outcome.trim();
        }
        if (notes != null) {
            this.notes = notes.isBlank() ? null : notes.trim();
        }
    }
}
