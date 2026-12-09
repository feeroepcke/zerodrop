package com.zerodrop.zerodrop.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record ActionEffectivenessResponse(
        long totalAcoes,
        long totalConcluidas,
        long totalRetidos,
        BigDecimal taxaRetencao,
        BigDecimal taxaRetencaoPercentual,
        BigDecimal receitaPreservada,
        List<ActionEffectivenessByTypeResponse> porTipoAcao
) {}
