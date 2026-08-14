package com.medislot;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class MedislotApplicationTests {

    @Test
    void contextLoads() {
        // Verifies the Spring application context starts successfully with an
        // embedded Mongo instance (see application-test.properties).
    }
}
