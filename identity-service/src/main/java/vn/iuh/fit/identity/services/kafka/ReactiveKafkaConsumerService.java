package vn.iuh.fit.identity.services.kafka;

import java.time.Duration;
import java.util.Collections;
import java.util.function.Function;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.Disposable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.kafka.receiver.KafkaReceiver;
import reactor.kafka.receiver.ReceiverOffset;
import reactor.kafka.receiver.ReceiverRecord;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReactiveKafkaConsumerService {

    private final KafkaReceiver<String, Object> kafkaReceiver;

    public <T> Disposable consume(String topic, Class<T> valueType, Function<T, Mono<Void>> processor) {
        return kafkaReceiver.receive()
            .filter(record -> record.topic().equals(topic))
            .flatMap(record -> {
                try {
                    @SuppressWarnings("unchecked")
                    T value = (T) record.value();
                    
                    return processor.apply(value)
                        .doOnSuccess(v -> {
                            record.receiverOffset().acknowledge();
                            log.debug("Message processed successfully from topic: {}, partition: {}, offset: {}", 
                                topic, record.partition(), record.offset());
                        })
                        .doOnError(error -> {
                            log.error("Error processing message from topic: {}, partition: {}, offset: {}", 
                                topic, record.partition(), record.offset(), error);
                            record.receiverOffset().acknowledge();
                        })
                        .onErrorResume(error -> {
                            log.error("Failed to process message, acknowledging to skip", error);
                            return Mono.empty();
                        });
                } catch (ClassCastException e) {
                    log.error("Failed to cast message value to {} from topic: {}", valueType.getName(), topic, e);
                    record.receiverOffset().acknowledge();
                    return Mono.empty();
                }
            })
            .subscribe(
                null,
                error -> log.error("Error in Kafka consumer for topic: {}", topic, error),
                () -> log.info("Kafka consumer completed for topic: {}", topic)
            );
    }

    public <T> Disposable consumeWithManualCommit(String topic, Class<T> valueType, 
                                                   Function<ReceiverRecord<String, Object>, Mono<Void>> processor) {
        return kafkaReceiver.receive()
            .filter(record -> record.topic().equals(topic))
            .flatMap(record -> {
                try {
                    return processor.apply(record)
                        .doOnSuccess(v -> {
                            record.receiverOffset().acknowledge();
                            log.debug("Message processed and acknowledged from topic: {}, partition: {}, offset: {}", 
                                topic, record.partition(), record.offset());
                        })
                        .doOnError(error -> {
                            log.error("Error processing message from topic: {}, partition: {}, offset: {}", 
                                topic, record.partition(), record.offset(), error);
                        })
                        .onErrorResume(error -> {
                            log.error("Failed to process message, will retry", error);
                            return Mono.empty();
                        });
                } catch (Exception e) {
                    log.error("Exception processing message from topic: {}", topic, e);
                    record.receiverOffset().acknowledge();
                    return Mono.empty();
                }
            })
            .subscribe(
                null,
                error -> log.error("Error in Kafka consumer for topic: {}", topic, error),
                () -> log.info("Kafka consumer completed for topic: {}", topic)
            );
    }

    public Flux<ReceiverRecord<String, Object>> receive(String topic) {
        return kafkaReceiver.receive()
            .filter(record -> record.topic().equals(topic))
            .doOnNext(record -> log.debug("Received message from topic: {}, partition: {}, offset: {}", 
                topic, record.partition(), record.offset()))
            .doOnError(error -> log.error("Error receiving messages from topic: {}", topic, error));
    }
}




