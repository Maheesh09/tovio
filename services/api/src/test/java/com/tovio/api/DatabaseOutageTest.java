package com.tovio.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.http.HttpStatus;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@DirtiesContext
class DatabaseOutageTest {

    private static final PostgreSQLContainer postgres = PostgresTestContainer.create();

    @Autowired private RestTestClient client;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        postgres.start();
        PostgresTestContainer.register(registry, postgres);
    }

    @Test
    void staysAliveButStopsBeingReady() {
        postgres.stop();

        client.get()
                .uri("/actuator/health/readiness")
                .exchange()
                .expectStatus()
                .isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
        client.get().uri("/actuator/health/liveness").exchange().expectStatus().isOk();
    }
}
