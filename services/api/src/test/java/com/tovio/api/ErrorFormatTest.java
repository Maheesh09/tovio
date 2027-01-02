package com.tovio.api;

import static org.assertj.core.api.Assertions.assertThat;

import com.tovio.api.error.ApiException;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.test.web.servlet.client.RestTestClient.BodyContentSpec;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@Import(ErrorFormatTest.FailingController.class)
@ExtendWith(OutputCaptureExtension.class)
class ErrorFormatTest {

    private static final String HEADER = "X-Correlation-Id";
    private static final String ID = "test-request-0001";
    private static final PostgreSQLContainer postgres = PostgresTestContainer.create();

    @Autowired private RestTestClient client;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        postgres.start();
        PostgresTestContainer.register(registry, postgres);
    }

    @Test
    void expectedFailureKeepsItsCodeAndMessage() {
        expectProblem("/test/expected", HttpStatus.CONFLICT, "EMAIL_TAKEN")
                .jsonPath("$.detail")
                .isEqualTo("This email is already in use.");
    }

    @Test
    void unknownAddressIsNotFound() {
        expectProblem("/no-such-page", HttpStatus.NOT_FOUND, "NOT_FOUND");
    }

    @Test
    void unexpectedFailureIsLoggedButNotShown(CapturedOutput output) {
        expectProblem("/test/unexpected", HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR")
                .consumeWith(result ->
                        assertThat(new String(result.getResponseBodyContent()))
                                .doesNotContain("secret", "IllegalStateException"));

        assertThat(output.getOut())
                .contains("secret internal text")
                .containsPattern("(?m)^.*ERROR.*" + ID + ".*Unexpected error");
    }

    @Test
    void errorRaisedOutsideAControllerUsesTheSameFormat() {
        expectProblem("/test/outside", HttpStatus.FORBIDDEN, "FORBIDDEN");
    }

    @Test
    void invalidFieldsAreListed() {
        client.post()
                .uri("/test/validated")
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"title\":\" \"}")
                .exchange()
                .expectStatus()
                .isBadRequest()
                .expectBody()
                .jsonPath("$.code")
                .isEqualTo("VALIDATION_FAILED")
                .jsonPath("$.errors[0].field")
                .isEqualTo("title")
                .jsonPath("$.errors[0].message")
                .isEqualTo("must not be blank");
    }

    @ParameterizedTest
    @ValueSource(strings = {"short", "has spaces in it", "<script>alert(1)</script>"})
    void unsafeCorrelationIdIsReplaced(String unsafe) {
        client.get()
                .uri("/actuator/health")
                .header(HEADER, unsafe)
                .exchange()
                .expectHeader()
                .value(HEADER, id -> assertThat(id).matches("[0-9a-f-]{36}"));
    }

    private BodyContentSpec expectProblem(String path, HttpStatus status, String code) {
        return client.get()
                .uri(path)
                .header(HEADER, ID)
                .exchange()
                .expectStatus()
                .isEqualTo(status)
                .expectHeader()
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectHeader()
                .valueEquals(HEADER, ID)
                .expectBody()
                .jsonPath("$.status")
                .isEqualTo(status.value())
                .jsonPath("$.code")
                .isEqualTo(code)
                .jsonPath("$.correlationId")
                .isEqualTo(ID);
    }

    @RestController
    static class FailingController {

        record Input(@NotBlank String title) {}

        @GetMapping("/test/expected")
        void expected() {
            throw new ApiException(
                    HttpStatus.CONFLICT, "EMAIL_TAKEN", "This email is already in use.");
        }

        @GetMapping("/test/unexpected")
        void unexpected() {
            throw new IllegalStateException("secret internal text");
        }

        @GetMapping("/test/outside")
        void outside(HttpServletResponse response) throws IOException {
            response.sendError(HttpStatus.FORBIDDEN.value());
        }

        @PostMapping("/test/validated")
        void validated(@Valid @RequestBody Input input) {}
    }
}
