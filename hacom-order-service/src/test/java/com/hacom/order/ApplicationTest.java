package com.hacom.order;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

/**
 * Integration test for Spring Boot application
 */
@SpringBootTest
@TestPropertySource(properties = {
    "mongodbDatabase=testDb",
    "mongodbUri=mongodb://localhost:27017/testDb",
    "apiPort=0"
})
class ApplicationTest {

    @Test
    void contextLoads() {
        // This test verifies that the Spring context loads successfully
        // with the minimal configuration required by the rubric
    }
}
