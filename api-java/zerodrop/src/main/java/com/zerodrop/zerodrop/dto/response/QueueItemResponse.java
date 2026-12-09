package com.zerodrop.zerodrop.dto.response;

import java.math.BigDecimal;

public record QueueItemResponse(
        String customerId,
        BigDecimal score,
        Integer posicao,
        String fatorDominante,
        String acaoSugerida,
        String fila,
        String contract,
        String internetService,
        Integer tenure,
        BigDecimal monthlyCharges,
        String ultimoResultadoAcao
) {}
