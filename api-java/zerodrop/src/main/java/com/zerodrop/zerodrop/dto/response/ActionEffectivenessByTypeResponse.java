package com.zerodrop.zerodrop.dto.response;

import java.math.BigDecimal;

public record ActionEffectivenessByTypeResponse(
        String tipo,
        long totalAcoes,
        long totalConcluidas,
        long totalRetidos,
        BigDecimal taxaSucesso,
        BigDecimal taxaSucessoPercentual
) {}
