package com.example.backend.domain.report.repository;

import com.example.backend.domain.report.entity.Report;
import com.example.backend.domain.risk.entity.RiskIssue;

public record MonthlyRiskRow(
        Report report,
        RiskIssue risk,
        String zoneName
) {
}
