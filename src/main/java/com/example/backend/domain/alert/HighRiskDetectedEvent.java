package com.example.backend.domain.alert;

import java.util.List;

public record HighRiskDetectedEvent(
        Long facilityId,
        List<Long> riskIds
) {
}
