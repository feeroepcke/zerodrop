package com.zerodrop.zerodrop.dto.response;

import java.math.BigDecimal;

public record ActionCatalogResponse(
        String acao,
        BigDecimal custoContato,
        BigDecimal custoOferta,
        BigDecimal custoTotal,
        BigDecimal taxaSalvamento
) {}
