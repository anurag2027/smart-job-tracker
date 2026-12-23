package com.jobtracker.dto.response;

public record DashboardSummaryResponse(
        long total,
        long wishlist,
        long applied,
        long assessment,
        long interview,
        long offer,
        long rejected,
        double responseRatePercent
) {}
