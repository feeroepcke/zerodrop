package com.zerodrop.zerodrop.dto.response;

import java.math.BigDecimal;

public record ActionCatalogResponse(
        String action,
        BigDecimal contactCost,
        BigDecimal offerCost,
        BigDecimal totalCost,
        BigDecimal saveRate
) {}
