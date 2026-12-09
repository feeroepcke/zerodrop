package com.zerodrop.zerodrop.dto.request;

import jakarta.validation.constraints.Size;

public record UpdateActionRequest(
        @Size(max = 60, message = "outcome must be at most 60 characters")
        String outcome,

        String notes
) {}
