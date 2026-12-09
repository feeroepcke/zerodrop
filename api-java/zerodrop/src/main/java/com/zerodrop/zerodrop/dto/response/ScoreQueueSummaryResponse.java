package com.zerodrop.zerodrop.dto.response;

import java.util.Map;

public record ScoreQueueSummaryResponse(
        long totalClientes,
        long agirAgora,
        long acaoBarata,
        long deixarQuieto,
        Map<String, Long> porAcaoSugerida
) {}
