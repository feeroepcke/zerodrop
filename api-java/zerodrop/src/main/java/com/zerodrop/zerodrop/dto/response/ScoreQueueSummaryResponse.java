package com.zerodrop.zerodrop.dto.response;

import java.util.Map;

public record ScoreQueueSummaryResponse(
        long totalClients,
        long actNow,
        long lowCostAction,
        long leaveAlone,
        Map<String, Long> bySuggestedAction
) {}
