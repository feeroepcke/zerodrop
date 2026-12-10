package com.zerodrop.zerodrop.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record FocusNextClientResponse(
        String customerId,
        BigDecimal score,
        Integer position,
        String queue,
        String dominantFactor,
        List<ScoreFactorResponse> factors,
        String suggestedAction,
        ActionCatalogResponse suggestedActionDetails,
        String contract,
        String internetService,
        Integer tenure,
        BigDecimal monthlyCharges,
        String latestActionOutcome,
        long actionsLoggedToday,
        int dailyGoal,
        long remainingInQueue
) {}
