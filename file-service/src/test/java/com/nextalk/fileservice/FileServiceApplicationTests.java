package com.nextalk.fileservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "nextalk.file.upload-dir=./build/test-uploads"
})
class FileServiceApplicationTests {

    @Test
    void contextLoads() {
        // Verifies the Spring context starts with Eureka disabled and a
        // throwaway upload directory, so this test never touches ./uploads.
    }
}
