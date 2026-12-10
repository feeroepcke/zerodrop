package com.zerodrop.zerodrop.dto.response;

public record QueueSummaryResponse(
        long totalClients,
        long actNow,
        long lowCostAction,
        long leaveAlone,
        long highRiskNotApproached,
        long clientsWithoutApproach,
        long pendingApproaches,
        long concludedApproaches,
        long actionsLoggedToday
) {}
