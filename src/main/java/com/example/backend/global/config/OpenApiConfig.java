package com.example.backend.global.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.LinkedHashMap;
import java.util.Map;

@Configuration
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
@OpenAPIDefinition(
        info = @Info(title = "Backend API", version = "v1"),
        // 접속한 주소(https 도메인/로컬) 그대로 요청하도록 상대 경로로 고정
        servers = @Server(url = "/"),
        security = @SecurityRequirement(name = "bearerAuth")
)
public class OpenApiConfig {

    static final String SMS_NOTICE = "※ 고위험 감지 시 CoolSMS로 현장 관리자에게 문자 알림이 발송됩니다. "
            + "CoolSMS 충전 잔액(토큰)을 모두 소모하면 알림이 가지 않을 수 있습니다.";

    static final String COLLECTION_NOTICE = "※ 종합 보고서는 한 달에 1번만 생성됩니다. "
            + "끝난 달만 생성할 수 있고(이번 달은 400), 해당 달 보고서가 이미 있거나 그 달 개별 보고서가 없으면 "
            + "생성되지 않고 204가 반환됩니다. 이 경우 다른 달로 요청하세요. (예: 2026-11은 이미 생성됨)";

    static final String DOC_DESCRIPTION = """
            ### 테스트 계정
            | 구분 | 아이디 | 비밀번호 | 역할 | 비고 |
            |---|---|---|---|---|
            | 관리자 | admin01 | Admin1234! | ADMIN | 포항 철강생산시설 개선공사 현장(siteId=1) 소유자 · 위험 이력 포함 전체 데이터 조회 |
            | 현장 관리자(작업자 화면 테스트용) | manager01 | Manager1234! | SITE_MANAGER | 포항 철강생산시설 개선공사 현장(siteId=1) |

            로그인 → 응답의 accessToken 복사 → 우측 상단 **Authorize**에 토큰만 붙여넣기 (Bearer 자동)
            """.formatted(SMS_NOTICE, COLLECTION_NOTICE);

    private static final Map<String, String> PATH_NOTES = Map.of(
            "/api/AI/yolo", SMS_NOTICE,
            "/api/video/upload", SMS_NOTICE,
            "/api/video/upload/batch", SMS_NOTICE + " 동시 분석 시 일부가 FAILED될 수 있습니다.",
            "/api/video/{videoId}/analysis", SMS_NOTICE,
            "/api/report/collection", COLLECTION_NOTICE,
            "/api/auth/signup", "role은 ADMIN 또는 SITE_MANAGER. SITE_MANAGER는 존재하는 siteName 필요.",
            "/api/history", "현장 소유자(sites.user_id) 계정으로만 조회됩니다.");

    private static final Map<String, String> TAG_ORDER = new LinkedHashMap<>();

    static {
        TAG_ORDER.put("auth-controller", "1. 인증");
        TAG_ORDER.put("dashboard-controller", "2. 대시보드");
        TAG_ORDER.put("video-controller", "3. 영상 관리");
        TAG_ORDER.put("storage-controller", "3. 영상 관리");
        TAG_ORDER.put("ai-integration-controller", "4. AI 연동");
        TAG_ORDER.put("risk-controller", "5. 위험 사항");
        TAG_ORDER.put("history-controller", "6. 위험 이력");
        TAG_ORDER.put("manager-controller", "7. 담당자");
        TAG_ORDER.put("worker-controller", "8. 작업자");
        TAG_ORDER.put("report-controller", "9. 개별 보고서");
        TAG_ORDER.put("report-list-controller", "10. 종합 보고서");
    }

    @Bean
    public OpenApiCustomizer tagOrderCustomizer() {
        return openApi -> {
            if (openApi.getInfo() != null) {
                openApi.getInfo().setDescription(DOC_DESCRIPTION);
            }
            if (openApi.getPaths() != null) {
                openApi.getPaths().values().forEach(path -> path.readOperations().forEach(op -> {
                    if (op.getTags() != null) {
                        op.setTags(op.getTags().stream().map(t -> TAG_ORDER.getOrDefault(t, t)).toList());
                    }
                }));
            }
            PATH_NOTES.forEach((p, note) -> {
                if (openApi.getPaths() != null && openApi.getPaths().get(p) != null) {
                    openApi.getPaths().get(p).readOperations().forEach(op -> op.setDescription(note));
                }
            });

            if (openApi.getComponents() != null && openApi.getComponents().getSchemas() != null
                    && openApi.getComponents().getSchemas().get("SignupRequest") != null) {
                Map<String, Object> example = new LinkedHashMap<>();
                example.put("loginId", "admin01");
                example.put("password", "Admin1234!");
                example.put("name", "관리자");
                example.put("hp", 1012345678L);
                example.put("email", "admin01@example.com");
                example.put("role", "ADMIN");
                openApi.getComponents().getSchemas().get("SignupRequest").setExample(example);
            }
            openApi.setTags(TAG_ORDER.values().stream().distinct().map(name -> new Tag().name(name)).toList());
        };
    }
}
