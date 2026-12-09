package com.zerodrop.zerodrop.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;

public record CreateActionRequest(
        @NotBlank(message = "customerId é obrigatório")
        String customerId,

        @NotBlank(message = "tipo é obrigatório")
        @Size(max = 150, message = "tipo deve ter no máximo 150 caracteres")
        String tipo,

        OffsetDateTime data,

        @NotBlank(message = "responsavel é obrigatório")
        @Size(max = 150, message = "responsavel deve ter no máximo 150 caracteres")
        String responsavel,

        @NotBlank(message = "resultado é obrigatório")
        @Size(max = 60, message = "resultado deve ter no máximo 60 caracteres")
        String resultado,

        String observacao
) {}
