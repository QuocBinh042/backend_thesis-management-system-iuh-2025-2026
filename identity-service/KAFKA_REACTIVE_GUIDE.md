# Kafka Reactive Setup Guide - Identity Service

## Tổng Quan

Identity Service sử dụng **Reactive Kafka** (reactor-kafka) để tương thích với WebFlux, trong khi các service khác (MVC) sử dụng Spring Kafka thông thường. Cả hai đều có thể giao tiếp với nhau vì sử dụng cùng serializers/deserializers.

## Dependencies

Đã thêm vào `build.gradle.kts`:
```kotlin
implementation("io.projectreactor.kafka:reactor-kafka:1.3.25")
implementation("org.springframework.kafka:spring-kafka")
```

## Cấu Hình

### 1. Kafka Configuration (`KafkaReactiveConfig.java`)

- **Producer**: Sử dụng `JsonSerializer` - tương thích với MVC services
- **Consumer**: Sử dụng `JsonDeserializer` - tương thích với MVC services
- **Idempotence**: Enabled để đảm bảo exactly-once semantics
- **Compression**: Snappy để tối ưu bandwidth
- **Manual Commit**: Consumer sử dụng manual commit để kiểm soát tốt hơn

### 2. Application YAML

Cấu hình Kafka trong `application-*.yaml`:
```yaml
spring:
  kafka:
    bootstrap-servers: localhost:19092  # hoặc kafka-1:9092 trong Docker
    producer:
      key-serializer: org.apache.kafka.common.serialization.StringSerializer
      value-serializer: org.springframework.kafka.support.serializer.JsonSerializer
    consumer:
      group-id: identity-group
      auto-offset-reset: earliest
      enable-auto-commit: false  # Manual commit
      key-deserializer: org.apache.kafka.common.serialization.StringDeserializer
      value-deserializer: org.springframework.kafka.support.serializer.JsonDeserializer
      properties:
        spring.json.trusted.packages: "*"
```

## Sử Dụng

### 1. Producer - Gửi Message

```java
@Service
@RequiredArgsConstructor
public class YourService {
    
    private final ReactiveKafkaProducerService kafkaProducer;
    
    public Mono<Void> sendUserCreatedEvent(User user) {
        return kafkaProducer.send(
            KafkaTopics.USER_CREATED,
            user.getId(),
            Map.of(
                "userId", user.getId(),
                "username", user.getUsername(),
                "email", user.getEmail(),
                "timestamp", Instant.now()
            )
        );
    }
    
    public Mono<Void> sendMessageWithoutKey(String topic, Object payload) {
        return kafkaProducer.send(topic, payload);
    }
}
```

### 2. Consumer - Nhận Message

#### Cách 1: Simple Consumer (Auto-ack)
```java
@Component
@RequiredArgsConstructor
public class UserEventConsumer {
    
    private final ReactiveKafkaConsumerService kafkaConsumer;
    
    @PostConstruct
    public void init() {
        kafkaConsumer.consume(
            KafkaTopics.USER_CREATED,
            Map.class,
            this::handleUserCreated
        );
    }
    
    private Mono<Void> handleUserCreated(Map<String, Object> event) {
        String userId = (String) event.get("userId");
        String username = (String) event.get("username");
        
        log.info("User created event received: userId={}, username={}", userId, username);
        
        return Mono.empty();
    }
}
```

#### Cách 2: Manual Commit Consumer
```java
@Component
@RequiredArgsConstructor
public class UserEventConsumer {
    
    private final ReactiveKafkaConsumerService kafkaConsumer;
    
    @PostConstruct
    public void init() {
        kafkaConsumer.consumeWithManualCommit(
            KafkaTopics.USER_CREATED,
            Map.class,
            this::handleUserCreatedWithCommit
        );
    }
    
    private Mono<Void> handleUserCreatedWithCommit(ReceiverRecord<String, Object> record) {
        Map<String, Object> event = (Map<String, Object>) record.value();
        String userId = (String) event.get("userId");
        
        return processUserCreated(event)
            .doOnSuccess(v -> record.receiverOffset().acknowledge())
            .doOnError(error -> {
                log.error("Failed to process, will retry", error);
            });
    }
    
    private Mono<Void> processUserCreated(Map<String, Object> event) {
        return Mono.fromRunnable(() -> {
            log.info("Processing user created event: {}", event);
        });
    }
}
```

#### Cách 3: Reactive Stream Consumer
```java
@Component
@RequiredArgsConstructor
public class UserEventConsumer {
    
    private final ReactiveKafkaConsumerService kafkaConsumer;
    
    @PostConstruct
    public void init() {
        kafkaConsumer.receive(KafkaTopics.USER_CREATED)
            .flatMap(record -> {
                Map<String, Object> event = (Map<String, Object>) record.value();
                return processEvent(event)
                    .doOnSuccess(v -> record.receiverOffset().acknowledge());
            })
            .subscribe(
                null,
                error -> log.error("Error in consumer", error)
            );
    }
}
```

## Tương Thích Với MVC Services

### Gửi từ Identity Service (Reactive) → Nhận ở MVC Service

**Identity Service (Reactive):**
```java
kafkaProducer.send("user.created", userId, userData);
```

**MVC Service (Traditional):**
```java
@KafkaListener(topics = "user.created", groupId = "thesis-group")
public void handleUserCreated(@Payload Map<String, Object> event) {
    // Process event
}
```

### Gửi từ MVC Service → Nhận ở Identity Service (Reactive)

**MVC Service:**
```java
@Autowired
private KafkaTemplate<String, Object> kafkaTemplate;

public void sendEvent() {
    kafkaTemplate.send("thesis.approved", thesisId, thesisData);
}
```

**Identity Service (Reactive):**
```java
kafkaConsumer.consume("thesis.approved", Map.class, this::handleThesisApproved);
```

## Best Practices

1. **Error Handling**: Luôn handle errors và acknowledge messages để tránh infinite retry
2. **Idempotency**: Implement idempotent handlers khi có thể
3. **Monitoring**: Log tất cả events để dễ debug
4. **Type Safety**: Sử dụng DTO classes thay vì Map khi có thể
5. **Backpressure**: Reactive streams tự động handle backpressure
6. **Resource Cleanup**: Dispose consumers khi application shutdown

## Performance Tuning

### Producer
- `batch.size`: 16384 (16KB) - tăng throughput
- `linger.ms`: 10 - giảm latency
- `compression.type`: snappy - giảm bandwidth

### Consumer
- `max.poll.records`: 100 - số records mỗi poll
- `enable.auto.commit`: false - manual commit để kiểm soát tốt hơn

## Testing

```java
@SpringBootTest
class KafkaReactiveTest {
    
    @Autowired
    private ReactiveKafkaProducerService producer;
    
    @Test
    void testSendMessage() {
        producer.send("test.topic", "key", Map.of("test", "value"))
            .block();
    }
}
```

## Troubleshooting

1. **Messages không được gửi**: Kiểm tra Kafka connection và topic tồn tại
2. **Messages không được nhận**: Kiểm tra group-id và consumer đã subscribe chưa
3. **Deserialization errors**: Đảm bảo trusted packages đúng
4. **Performance issues**: Tăng batch size và adjust poll records

## Lưu Ý

- Reactive Kafka hoàn toàn tương thích với Spring Kafka (MVC)
- Cùng serializers/deserializers đảm bảo compatibility
- Manual commit cho phép kiểm soát tốt hơn nhưng cần handle errors cẩn thận
- Reactive streams tự động handle backpressure và concurrency




