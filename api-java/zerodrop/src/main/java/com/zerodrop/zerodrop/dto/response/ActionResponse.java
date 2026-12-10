package com.zerodrop.zerodrop.dto.response;

import java.time.OffsetDateTime;

public record ActionResponse(
        Long id,
        String customerId,
        String type,
        OffsetDateTime date,
        String owner,
        String outcome,
        String notes
) {}
