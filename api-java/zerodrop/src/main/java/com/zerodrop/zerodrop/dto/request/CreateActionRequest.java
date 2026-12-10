package com.zerodrop.zerodrop.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;

public record CreateActionRequest(
        @NotBlank(message = "customerId is required")
        String customerId,

        @NotBlank(message = "type is required")
        @Size(max = 150, message = "type must be at most 150 characters")
        String type,

        OffsetDateTime date,

        @NotBlank(message = "owner is required")
        @Size(max = 150, message = "owner must be at most 150 characters")
        String owner,

        @NotBlank(message = "outcome is required")
        @Size(max = 60, message = "outcome must be at most 60 characters")
        String outcome,

        String notes
) {}
