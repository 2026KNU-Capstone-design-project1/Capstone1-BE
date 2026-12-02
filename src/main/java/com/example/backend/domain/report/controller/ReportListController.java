package com.example.backend.domain.report.controller;

import com.example.backend.domain.report.repository.ReportRepository;
import com.example.backend.domain.report.service.CollectionReportService;
import com.example.backend.domain.report.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.time.YearMonth;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.backend.domain.report.dto.CollectionReportDetailResponse;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@RestController
public class ReportListController
{

    private final ReportService reportService;
    private final CollectionReportService collectionReportService;

    public ReportListController(
            ReportService reportService,
            CollectionReportService collectionReportService
    ) {
        this.reportService = reportService;
        this.collectionReportService = collectionReportService;
    }

    @PostMapping("/api/report/collection")
    public ResponseEntity<Long> createCollectionReport(
            @RequestParam("month") YearMonth month
    ) {
        return collectionReportService.createMonthly(month)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @GetMapping("/api/report")
    public List<ReportRepository.ReportListItem> getReports()
    {
        return reportService.getReportList();
    }

    @GetMapping("/api/report/collection/{reportId}")
    public CollectionReportDetailResponse getCollectionReport(
            @PathVariable("reportId") Long reportId
    ) { return reportService.getCollectionReport(reportId); }
}