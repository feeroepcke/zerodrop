package com.zerodrop.zerodrop.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record ScoreResponse(
        String customerId,
        BigDecimal score,
        Integer posicao,
        String fatorDominante,
        List<ScoreFactorResponse> fatores,
        String acaoSugerida,
        String fila,
        BigDecimal margemAnual,
        BigDecimal receitaRisco,
        BigDecimal lucroEsperado,
        Integer posicaoReceita
) {}
