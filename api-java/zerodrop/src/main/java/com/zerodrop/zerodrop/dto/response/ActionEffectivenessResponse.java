package com.zerodrop.zerodrop.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record ActionEffectivenessResponse(
        long totalActions,
        long totalConcluded,
        long totalRetained,
        BigDecimal retentionRate,
        BigDecimal retentionRatePercent,
        BigDecimal preservedRevenue,
        List<ActionEffectivenessByTypeResponse> byActionType
) {}
