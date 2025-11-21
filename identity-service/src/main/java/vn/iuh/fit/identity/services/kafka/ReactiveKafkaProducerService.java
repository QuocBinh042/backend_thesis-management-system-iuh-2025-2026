package vn.iuh.fit.identity.services.kafka;

import java.time.Duration;
import java.util.Map;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;
import reactor.kafka.sender.KafkaSender;
import reactor.kafka.sender.SenderRecord;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReactiveKafkaProducerService {

    private final KafkaSender<String, Object> kafkaSender;

    public Mono<Void> send(String topic, String key, Object value) {
        return send(topic, key, value, null);
    }

    public Mono<Void> send(String topic, String key, Object value, Map<String, Object> headers) {
        SenderRecord<String, Object, Void> record = SenderRecord.create(
                topic,
                null,
                System.currentTimeMillis(),
                key,
                value,
                null);

        return kafkaSender.send(Mono.just(record))
                .doOnNext(result -> {
                    Exception exception = result.exception();
                    if (exception == null) {
                        log.debug("Message sent successfully to topic: {}, key: {}, offset: {}",
                                topic, key, result.recordMetadata() != null ? result.recordMetadata().offset() : "N/A");
                    } else {
                        log.error("Failed to send message to topic: {}, key: {}", topic, key, exception);
                    }
                })
                .doOnError(error -> log.error("Error sending message to topic: {}, key: {}", topic, key, error))
                .then()
                .timeout(Duration.ofSeconds(10))
                .onErrorResume(error -> {
                    log.error("Timeout or error sending message to topic: {}, key: {}", topic, key, error);
                    return Mono.empty();
                });
    }

    public Mono<Void> send(String topic, Object value) {
        return send(topic, null, value);
    }
}
