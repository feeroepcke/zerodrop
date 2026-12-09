package com.zerodrop.zerodrop.dto.response;

import java.time.OffsetDateTime;

public record ActionResponse(
        Long id,
        String customerId,
        String tipo,
        OffsetDateTime data,
        String responsavel,
        String resultado,
        String observacao
) {}
