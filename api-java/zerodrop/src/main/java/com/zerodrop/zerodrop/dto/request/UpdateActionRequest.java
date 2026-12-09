package com.zerodrop.zerodrop.dto.request;

import jakarta.validation.constraints.Size;

public record UpdateActionRequest(
        @Size(max = 60, message = "resultado deve ter no máximo 60 caracteres")
        String resultado,

        String observacao
) {}
