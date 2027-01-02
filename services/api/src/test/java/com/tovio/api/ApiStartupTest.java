package com.tovio.api;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class ApiStartupTest {

    private static final PostgreSQLContainer postgres = PostgresTestContainer.create();

    @Autowired private RestTestClient client;
    @Autowired private JdbcClient jdbc;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        postgres.start();
        PostgresTestContainer.register(registry, postgres);
    }

    @Test
    void isReadyWhenTheDatabaseIsUp() {
        client.get()
                .uri("/actuator/health/readiness")
                .exchange()
                .expectStatus()
                .isOk()
                .expectBody()
                .json("{\"status\":\"UP\"}");
    }

    @Test
    void healthHidesInternalDetails() {
        client.get()
                .uri("/actuator/health")
                .exchange()
                .expectBody()
                .jsonPath("$.components")
                .doesNotExist();
    }

    @Test
    void otherActuatorEndpointsAreNotExposed() {
        client.get().uri("/actuator/env").exchange().expectStatus().isNotFound();
    }

    @Test
    void flywayKeepsItsHistoryInTheAppSchema() {
        var schema =
                jdbc.sql(
                                "SELECT schemaname FROM pg_tables"
                                        + " WHERE tablename = 'flyway_schema_history'")
                        .query(String.class)
                        .single();

        assertThat(schema).isEqualTo("app");
    }

    @Test
    void connectsAsTheLimitedDatabaseUser() {
        assertThat(jdbc.sql("SELECT current_user").query(String.class).single())
                .isEqualTo("tovio_app");
    }
}
