package com.zerodrop.zerodrop.dto.response;

import java.math.BigDecimal;

public record ScoreFactorResponse(
        String fator,
        BigDecimal peso
) {}
