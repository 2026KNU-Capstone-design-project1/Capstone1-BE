package com.example.backend.domain.alert;

import com.example.backend.domain.risk.entity.RiskIssue;
import com.example.backend.domain.risk.entity.RiskLevel;
import com.example.backend.domain.risk.repository.RiskRepository;
import com.example.backend.global.sms.SmsSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.List;

@Service
public class HighRiskAlertService {

    private static final Logger LOGGER = LoggerFactory.getLogger(
            HighRiskAlertService.class
    );

    private final RiskRepository riskRepository;
    private final AlertTargetRepository alertTargetRepository;
    private final SmsSender smsSender;

    public HighRiskAlertService(
            RiskRepository riskRepository,
            AlertTargetRepository alertTargetRepository,
            SmsSender smsSender
    ) {
        this.riskRepository = riskRepository;
        this.alertTargetRepository = alertTargetRepository;
        this.smsSender = smsSender;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onHighRiskDetected(HighRiskDetectedEvent event) {
        try {
            List<String> hazards = riskRepository.findAllById(event.riskIds())
                    .stream()
                    .filter(risk -> risk.getRiskLevel() == RiskLevel.HIGH
                            || RiskLevel.HIGH.name().equals(risk.getDisplayRiskLevel()))
                    .map(RiskIssue::getHazard)
                    .toList();

            if (hazards.isEmpty()) {
                return;
            }

            List<String> phones = alertTargetRepository
                    .findSiteManagerPhones(event.facilityId())
                    .stream()
                    .map(HighRiskAlertService::toPhoneNumber)
                    .distinct()
                    .toList();

            if (phones.isEmpty()) {
                LOGGER.warn(
                        "고위험 알림 수신자가 없습니다: facilityId={}",
                        event.facilityId()
                );
                return;
            }

            String place = alertTargetRepository
                    .findPlaceName(event.facilityId())
                    .filter(name -> !name.isBlank())
                    .orElse("현장");

            smsSender.send(phones, message(place, hazards));
        } catch (RuntimeException exception) {
            LOGGER.error(
                    "고위험 SMS 알림 발송에 실패했습니다: facilityId={}, riskIds={}",
                    event.facilityId(),
                    event.riskIds(),
                    exception
            );
        }
    }

    static String message(String place, List<String> hazards) {
        String first = hazards.getFirst() == null ? "위험요소" : hazards.getFirst();
        String summary = hazards.size() == 1
                ? first
                : first + " 외 " + (hazards.size() - 1) + "건";

        return "[위험 알림] %s에서 고위험 %d건 감지: %s. 즉시 확인 바랍니다.".formatted(
                place,
                hazards.size(),
                summary
        );
    }

    static String toPhoneNumber(Long hp) {
        return "0" + hp;
    }
}
