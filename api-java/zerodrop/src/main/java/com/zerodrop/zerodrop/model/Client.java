package com.zerodrop.zerodrop.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "clientes")
public class Client {
    @Id
    @Column(name = "customer_id")
    private String customerId;

    private String gender;
    private Integer seniorCitizen;
    private String partner;
    private String dependents;
    private Integer tenure;
    private String phoneService;
    private String multipleLines;
    private String internetService;
    private String onlineSecurity;
    private String onlineBackup;
    private String deviceProtection;
    private String techSupport;
    private String streamingTv;
    private String streamingMovies;
    private String contract;
    private String paperlessBilling;
    private String paymentMethod;
    private BigDecimal monthlyCharges;
    private BigDecimal totalCharges;

    @Column(name = "conjunto")
    private String datasetSplit;

    @Column(name = "cancelou")
    private Integer churned;

    public String getCustomerId() {
        return customerId;
    }

    public String getGender() {
        return gender;
    }

    public Integer getSeniorCitizen() {
        return seniorCitizen;
    }

    public String getPartner() {
        return partner;
    }

    public String getDependents() {
        return dependents;
    }

    public Integer getTenure() {
        return tenure;
    }

    public String getPhoneService() {
        return phoneService;
    }

    public String getMultipleLines() {
        return multipleLines;
    }

    public String getInternetService() {
        return internetService;
    }

    public String getOnlineSecurity() {
        return onlineSecurity;
    }

    public String getOnlineBackup() {
        return onlineBackup;
    }

    public String getDeviceProtection() {
        return deviceProtection;
    }

    public String getTechSupport() {
        return techSupport;
    }

    public String getStreamingTv() {
        return streamingTv;
    }

    public String getStreamingMovies() {
        return streamingMovies;
    }

    public String getContract() {
        return contract;
    }

    public String getPaperlessBilling() {
        return paperlessBilling;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public BigDecimal getMonthlyCharges() {
        return monthlyCharges;
    }

    public BigDecimal getTotalCharges() {
        return totalCharges;
    }

    public String getDatasetSplit() {
        return datasetSplit;
    }

    public Integer getChurned() {
        return churned;
    }
}
