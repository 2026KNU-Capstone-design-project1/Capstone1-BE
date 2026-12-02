package com.example.backend.domain.report.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.YearMonth;

@Component
public class MonthlyReportScheduler {

    private static final Logger LOGGER = LoggerFactory.getLogger(
            MonthlyReportScheduler.class
    );

    private final CollectionReportService collectionReportService;

    public MonthlyReportScheduler(
            CollectionReportService collectionReportService
    ) {
        this.collectionReportService = collectionReportService;
    }

    @Scheduled(cron = "0 0 1 1 * *", zone = "Asia/Seoul")
    public void createLastMonthReport() {
        YearMonth lastMonth = YearMonth.now(CollectionReportService.SEOUL)
                .minusMonths(1);
        try {
            collectionReportService.createMonthly(lastMonth);
        } catch (RuntimeException exception) {
            LOGGER.error(
                    "{} 종합 보고서 자동 생성에 실패했습니다. "
                            + "POST /api/report/collection?month={} 로 다시 생성할 수 있습니다.",
                    lastMonth,
                    lastMonth,
                    exception
            );
        }
    }
}
