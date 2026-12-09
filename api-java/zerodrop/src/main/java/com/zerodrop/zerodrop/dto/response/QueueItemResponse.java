package com.zerodrop.zerodrop.dto.response;

import java.math.BigDecimal;

public record QueueItemResponse(
        String customerId,
        BigDecimal score,
        Integer position,
        String dominantFactor,
        String suggestedAction,
        String queue,
        String contract,
        String internetService,
        Integer tenure,
        BigDecimal monthlyCharges,
        String latestActionOutcome
) {}
