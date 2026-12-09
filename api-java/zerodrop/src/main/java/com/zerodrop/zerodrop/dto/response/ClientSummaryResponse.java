package com.zerodrop.zerodrop.dto.response;

import java.math.BigDecimal;

public record ClientSummaryResponse(
        String customerId,
        String contract,
        String internetService,
        Integer tenure,
        BigDecimal monthlyCharges
) {}
