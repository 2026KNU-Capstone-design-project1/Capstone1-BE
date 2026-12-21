package com.example.backend.global.sms;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
public class SmsSender {

    private static final Logger LOGGER = LoggerFactory.getLogger(SmsSender.class);

    private final RestClient restClient;
    private final String apiKey;
    private final String apiSecret;
    private final String sender;

    public SmsSender(
            @Value("${coolsms.base-url:https://api.solapi.com}") String baseUrl,
            @Value("${coolsms.api-key:}") String apiKey,
            @Value("${coolsms.api-secret:}") String apiSecret,
            @Value("${coolsms.sender:}") String sender
    ) {
        SimpleClientHttpRequestFactory requestFactory =
                new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(5));
        requestFactory.setReadTimeout(Duration.ofSeconds(10));

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
        this.apiKey = apiKey;
        this.apiSecret = apiSecret;
        this.sender = sender;
    }

    public void send(List<String> recipients, String text) {
        if (recipients.isEmpty()) {
            return;
        }

        if (apiKey.isBlank() || apiSecret.isBlank() || sender.isBlank()) {
            LOGGER.info(
                    "SMS 설정이 없어 발송을 건너뜁니다: recipients={}, text={}",
                    recipients.size(),
                    text
            );
            return;
        }

        List<Map<String, String>> messages = recipients.stream()
                .map(to -> Map.of("to", to, "from", sender, "text", text))
                .toList();

        restClient.post()
                .uri("/messages/v4/send-many/detail")
                .header(HttpHeaders.AUTHORIZATION, authorization())
                .body(Map.of("messages", messages))
                .retrieve()
                .toBodilessEntity();

        LOGGER.info("SMS를 발송했습니다: recipients={}", recipients.size());
    }

    private String authorization() {
        String date = Instant.now().toString();
        String salt = UUID.randomUUID().toString().replace("-", "");

        return "HMAC-SHA256 apiKey=%s, date=%s, salt=%s, signature=%s".formatted(
                apiKey,
                date,
                salt,
                hmacSha256(apiSecret, date + salt)
        );
    }

    static String hmacSha256(String secret, String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(
                    secret.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256"
            ));
            return HexFormat.of().formatHex(
                    mac.doFinal(data.getBytes(StandardCharsets.UTF_8))
            );
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("SMS 인증 서명을 만들지 못했습니다.", exception);
        }
    }
}
