package com.zerodrop.zerodrop.dto.response;

import java.util.List;

public record ClientSheetResponse(
        ClientResponse cliente,
        ScoreResponse score,
        ActionCatalogResponse acaoSugeridaDetalhes,
        List<ActionResponse> historicoAcoes
) {}
