package com.zerodrop.zerodrop.dto.response;

import java.math.BigDecimal;

public record ScoreSummaryResponse(
        String customerId,
        BigDecimal score,
        Integer position,
        String dominantFactor,
        String suggestedAction,
        String queue
) {}
