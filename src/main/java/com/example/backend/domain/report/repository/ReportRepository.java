package com.example.backend.domain.report.repository;
import com.example.backend.domain.report.entity.Report;
import com.fasterxml.jackson.annotation.JsonGetter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ReportRepository extends JpaRepository<Report, Long>
    {
        interface ReportListItem {
            Long getReportId();
            String getReportType();
            String getTitle();
            String getHazard();
            String getLocation();
            String getRiskType();
            String getRiskLevel();
            String getDisplayRiskLevel();
            String getAnalysisPeriod();
            Long getIncludedRiskCount();
            String getCreatedAt();

            @JsonGetter("risk_level")
            default String jsonRiskLevel() {
                return getRiskLevel();
            }

            @JsonGetter("display_risk_level")
            default String jsonDisplayRiskLevel() {
                return getDisplayRiskLevel();
            }
    }

    @Query(value = """
            SELECT r.id AS "reportId",
                   r.report_type AS "reportType",
                   CASE WHEN r.report_type = 'COLLECTION' THEN r.title END AS "title",
                   CASE WHEN r.report_type = 'INDIVIDUAL'THEN linked.hazard END AS "hazard",
                   CASE WHEN r.report_type = 'INDIVIDUAL' THEN linked.location END AS "location",
                   CASE WHEN r.report_type = 'INDIVIDUAL' THEN linked.risk_type END AS "riskType",
                   CASE WHEN r.report_type = 'INDIVIDUAL' THEN linked.risk_level END AS "riskLevel",
                   CASE WHEN r.report_type = 'INDIVIDUAL' THEN linked.display_risk_level END AS "displayRiskLevel",
                   CASE WHEN r.report_type = 'COLLECTION'THEN to_char(month.start_at - interval '1 month', 'YYYY.MM.DD')
                             || '~' ||
                             to_char(month.start_at - interval '1 day', 'YYYY.MM.DD')
                        END AS "analysisPeriod",
                   CASE WHEN r.report_type = 'COLLECTION' THEN linked.risk_count END AS "includedRiskCount",
                   to_char(r.created_at AT TIME ZONE 'Asia/Seoul', 'YYYY-MM-DD"T"HH24:MI:SS"+09:00"') AS "createdAt"
            FROM reports r CROSS JOIN LATERAL (
                SELECT date_trunc('month', r.created_at AT TIME ZONE 'Asia/Seoul') AS start_at
            ) month
            LEFT JOIN LATERAL (
                 SELECT count(DISTINCT link.risk_issue_id) AS risk_count,
                        max(risk.hazard) AS hazard,
                        max(risk.location) AS location,
                        max(risk.risk_type) AS risk_type,
                        max(risk.risk_level) AS risk_level,
                        max(risk.display_risk_level) AS display_risk_level
                 FROM report_risk_issues link
                 LEFT JOIN risks_issue risk ON risk.id = link.risk_issue_id
                 WHERE link.report_id = r.id
            ) linked ON TRUE
            ORDER BY r.created_at DESC NULLS LAST, r.id DESC
            """, nativeQuery = true)
    List<ReportListItem> findReportList();

        interface CollectionDetailRow
        {
            Long getReportId();
            String getTitle();
            String getSiteName();
            String getAnalysisPeriod();
            Long getIncludedRiskCount();
            String getDetailPayload();
        }

        @Query(value = """
            SELECT r.id AS "reportId",
                   r.title AS "title",
                   (
                       SELECT site.name
                       FROM report_risk_issues link
                       JOIN risks_issue risk ON risk.id = link.risk_issue_id
                       JOIN facilities facility ON facility.id = risk.facility_id
                       JOIN zones zone ON zone.id = facility.zone_id
                       JOIN sites site ON site.id = zone.site_id
                       WHERE link.report_id = r.id
                       ORDER BY link.id
                       LIMIT 1
                   ) AS "siteName",
                   to_char(month_start.value - interval '1 month', 'YYYY.MM.DD')
                       || '~' ||
                   to_char(month_start.value - interval '1 day', 'YYYY.MM.DD')
                       AS "analysisPeriod",
                   (
                       SELECT count(DISTINCT link.risk_issue_id)
                       FROM report_risk_issues link
                       WHERE link.report_id = r.id
                   ) AS "includedRiskCount",
                   CAST(r.detail_payload AS text) AS "detailPayload"
            FROM reports r CROSS JOIN LATERAL (
                SELECT date_trunc(
                    'month', r.created_at AT TIME ZONE 'Asia/Seoul'
                ) AS value
            ) month_start
            WHERE r.id = :reportId AND r.report_type = 'COLLECTION'
            """, nativeQuery = true)
        java.util.Optional<CollectionDetailRow> findCollectionDetail(
                @org.springframework.data.repository.query.Param("reportId")
                Long reportId
        );

        @Query("""
            SELECT new com.example.backend.domain.report.repository.MonthlyRiskRow(report, risk, zone.name)
            FROM Report report
            JOIN ReportRiskIssue link ON link.reportId = report.id
            JOIN RiskIssue risk ON risk.id = link.riskIssueId
            LEFT JOIN Facility facility ON facility.id = risk.facilityId
            LEFT JOIN facility.zone zone
            WHERE report.reportType = 'INDIVIDUAL'
              AND report.createdAt >= :from AND report.createdAt < :to
            ORDER BY report.createdAt DESC, report.id DESC
            """)
        List<MonthlyRiskRow> findIndividualRisksCreatedBetween(
                @org.springframework.data.repository.query.Param("from")
                java.time.OffsetDateTime from,
                @org.springframework.data.repository.query.Param("to")
                java.time.OffsetDateTime to
        );

        @Query("""
            SELECT count(report) > 0 FROM Report report
            WHERE report.reportType = 'COLLECTION'
              AND report.createdAt >= :from AND report.createdAt < :to
            """)
        boolean existsCollectionCreatedBetween(
                @org.springframework.data.repository.query.Param("from")
                java.time.OffsetDateTime from,
                @org.springframework.data.repository.query.Param("to")
                java.time.OffsetDateTime to
        );

        @Query(value = """
        SELECT * FROM reports WHERE id = :reportId AND report_type = 'INDIVIDUAL'
            """, nativeQuery = true)
        java.util.Optional<Report> findIndividualById(
                @org.springframework.data.repository.query.Param("reportId")
                Long reportId
        );
}
