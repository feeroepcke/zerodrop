package com.zerodrop.zerodrop.dto.response;

import java.util.List;

public record ClientSheetResponse(
        ClientResponse client,
        ScoreResponse score,
        ActionCatalogResponse suggestedActionDetails,
        List<ActionResponse> actionHistory
) {}
