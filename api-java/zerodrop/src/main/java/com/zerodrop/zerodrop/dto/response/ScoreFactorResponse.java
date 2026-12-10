package com.zerodrop.zerodrop.dto.response;

import com.fasterxml.jackson.annotation.JsonAlias;

import java.math.BigDecimal;

public record ScoreFactorResponse(
        @JsonAlias("fator") String factor,
        @JsonAlias("peso") BigDecimal weight
) {}
