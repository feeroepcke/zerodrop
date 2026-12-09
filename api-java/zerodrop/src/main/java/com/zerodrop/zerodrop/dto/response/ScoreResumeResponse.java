package com.zerodrop.zerodrop.dto.response;

import java.math.BigDecimal;

public record ScoreResumeResponse(
        String customerId,
        BigDecimal score,
        Integer posicao,
        String fatorDominante,
        String acaoSugerida,
        String fila
) {}
