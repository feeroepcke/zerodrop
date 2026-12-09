package com.zerodrop.zerodrop.exception;

import java.time.OffsetDateTime;

public record ApiError(int status, String erro, String mensagem, OffsetDateTime timestamp) {

    public static ApiError of(int status, String erro, String mensagem) {
        return new ApiError(status, erro, mensagem, OffsetDateTime.now());
    }
}
