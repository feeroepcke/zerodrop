package com.zerodrop.zerodrop.dto.response;

import java.math.BigDecimal;

public record ActionEffectivenessByTypeResponse(
        String type,
        long totalActions,
        long totalConcluded,
        long totalRetained,
        BigDecimal successRate,
        BigDecimal successRatePercent
) {}
