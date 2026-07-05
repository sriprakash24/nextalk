package com.nextalk.aiservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "groq.api.key=test-key"
})
class AiServiceApplicationTests {

    @Test
    void contextLoads() {
        // Verifies the Spring context starts with Eureka registration disabled.
    }
}
