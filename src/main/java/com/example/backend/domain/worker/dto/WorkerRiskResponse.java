package com.example.backend.domain.worker.dto;

import com.example.backend.domain.risk.entity.RiskLevel;

public record WorkerRiskResponse(
        Long id,
        String hazard,
        String zoneName,
        String facilityName,
        RiskLevel level
) {
}
