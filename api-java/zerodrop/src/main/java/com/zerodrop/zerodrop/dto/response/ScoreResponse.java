package com.zerodrop.zerodrop.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record ScoreResponse(
        String customerId,
        BigDecimal score,
        Integer position,
        String dominantFactor,
        List<ScoreFactorResponse> factors,
        String suggestedAction,
        String queue,
        BigDecimal annualMargin,
        BigDecimal revenueAtRisk,
        BigDecimal expectedProfit,
        Integer revenuePosition
) {}
