package com.example.backend.domain.worker.dto;

import com.example.backend.domain.risk.entity.RiskLevel;
import com.example.backend.domain.risk.entity.RiskStatus;

public record WorkerRiskResponse(
        Long id,
        String hazard,
        String zoneName,
        String facilityName,
        RiskLevel level,
        String displayRiskLevel,
        RiskStatus status
) {
}
