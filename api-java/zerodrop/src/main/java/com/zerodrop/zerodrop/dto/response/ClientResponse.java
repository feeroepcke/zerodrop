package com.zerodrop.zerodrop.dto.response;

import java.math.BigDecimal;

public record ClientResponse(
        String customerId,
        String gender,
        boolean idoso,
        String partner,
        String dependents,
        Integer tenure,
        String phoneService,
        String multipleLines,
        String internetService,
        String onlineSecurity,
        String onlineBackup,
        String deviceProtection,
        String techSupport,
        String streamingTv,
        String streamingMovies,
        String contract,
        String paperlessBilling,
        String paymentMethod,
        BigDecimal monthlyCharges,
        BigDecimal totalCharges,
        String conjunto,
        boolean cancelou
) {}
