package com.nextalk.notificationservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.kafka.KafkaAutoConfiguration"
})
class NotificationServiceApplicationTests {

    @Test
    void contextLoads() {
        // Verifies the Spring context starts with Eureka + Kafka auto-config disabled
        // so this test doesn't require a live broker.
    }
}
