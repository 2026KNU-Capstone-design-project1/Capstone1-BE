package com.example.backend.domain.risk.dto;

import com.example.backend.domain.risk.entity.RiskIssue;
import com.example.backend.domain.risk.entity.RiskLevel;
import com.example.backend.domain.risk.entity.RiskStatus;
import com.fasterxml.jackson.annotation.JsonGetter;

import java.time.OffsetDateTime;

public record RiskResponse(
        Long id,
        Long facilityId,
        String facilityName,
        String zoneName,
        String riskType,
        String hazard,
        RiskStatus status,
        RiskLevel riskLevel,
        String displayRiskLevel,
        Long firstDetectedMs,
        Long lastDetectedMs,
        OffsetDateTime resolvedAt,
        String evidence,
        OffsetDateTime createdAt,
        Long userId,
        String managerName,
        String location
) {

    @JsonGetter("risk_level")
    public RiskLevel jsonRiskLevel() {
        return riskLevel;
    }

    @JsonGetter("display_risk_level")
    public String jsonDisplayRiskLevel() {
        return displayRiskLevel;
    }

    public static RiskResponse from(
            RiskIssue risk,
            String managerName,
            String facilityName,
            String zoneName
    ) {
        return new RiskResponse(
                risk.getId(),
                risk.getFacilityId(),
                facilityName,
                zoneName,
                risk.getRiskType(),
                risk.getHazard(),
                risk.getStatus(),
                risk.getRiskLevel(),
                risk.getDisplayRiskLevel(),
                risk.getFirstDetectedMs(),
                risk.getLastDetectedMs(),
                risk.getResolvedAt(),
                risk.getEvidence(),
                risk.getCreatedAt(),
                risk.getUserId(),
                managerName,
                risk.getLocation()
        );
    }

    public static RiskResponse from(
            RiskIssue risk,
            String managerName
    ) {
        return from(risk, managerName, null, null);
    }

    public static RiskResponse from(RiskIssue risk) {
        return from(risk, null);
    }
}
