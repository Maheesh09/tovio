package com.tovio.api;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

/** Uses the real setup script, so tests run with the same limited database user as the service. */
final class PostgresTestContainer {

    private static final String APP_PASSWORD = "test-app-password";

    private PostgresTestContainer() {}

    static PostgreSQLContainer create() {
        return new PostgreSQLContainer(
                        DockerImageName.parse("pgvector/pgvector:1.0.0-pg18")
                                .asCompatibleSubstituteFor("postgres"))
                .withDatabaseName("tovio")
                .withUsername("postgres")
                .withEnv("APP_DB_PASSWORD", APP_PASSWORD)
                .withEnv("AI_DB_PASSWORD", "test-ai-password")
                .withCopyFileToContainer(
                        MountableFile.forHostPath("../../infra/postgres/init.sh", 0755),
                        "/docker-entrypoint-initdb.d/init.sh");
    }

    static void register(DynamicPropertyRegistry registry, PostgreSQLContainer postgres) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.password", () -> APP_PASSWORD);
    }
}
