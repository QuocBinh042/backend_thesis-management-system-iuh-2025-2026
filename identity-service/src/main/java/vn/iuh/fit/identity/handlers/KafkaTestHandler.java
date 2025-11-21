package vn.iuh.fit.identity.handlers;

import java.time.Instant;
import java.util.Map;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.configurations.KafkaTopics;
import vn.iuh.fit.identity.services.kafka.ReactiveKafkaProducerService;
import vn.iuh.kafka.dto.EmailNotificationMessage;

@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaTestHandler {

    private final ReactiveKafkaProducerService kafkaProducer;

    public Mono<ServerResponse> sendTestEmail(ServerRequest request) {
        return request.bodyToMono(new ParameterizedTypeReference<Map<String, String>>() {})
            .switchIfEmpty(Mono.just(Map.of()))
            .flatMap(body -> {
                String to = body.get("to");
                if (to == null || to.isBlank()) {
                    return ServerResponse.badRequest().bodyValue(Map.of(
                        "status", "error",
                        "message", "Missing 'to' field"
                    ));
                }

                String subject = body.getOrDefault("subject", "Test Email from Identity Service");
                String content = body.getOrDefault("body", "This is a test email sent via Kafka from Identity Service.");

                EmailNotificationMessage message = EmailNotificationMessage.builder()
                    .to(to)
                    .subject(subject)
                    .body(content)
                    .senderAlias("NOREPLY")
                    .isHtml(false)
                    .timestamp(Instant.now())
                    .build();

                return kafkaProducer.send(KafkaTopics.EMAIL_NOTIFICATION, to, message)
                    .then(ServerResponse.ok().bodyValue(Map.of(
                        "status", "success",
                        "message", "Email notification sent to Kafka topic",
                        "to", to
                    )))
                    .doOnSuccess(result -> log.info("Test email notification sent to Kafka: to={}", to))
                    .onErrorResume(error -> {
                        log.error("Failed to send test email notification", error);
                        return ServerResponse.status(500).bodyValue(Map.of(
                            "status", "error",
                            "message", "Failed to send: " + error.getMessage()
                        ));
                    });
            });
    }
}

