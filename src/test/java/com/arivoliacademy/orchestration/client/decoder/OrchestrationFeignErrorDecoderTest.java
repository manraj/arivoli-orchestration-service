package com.arivoliacademy.orchestration.client.decoder;

import com.arivoliacademy.maan.core.api.ErrorResponse;
import com.arivoliacademy.maan.core.api.FieldErrorDetail;
import com.arivoliacademy.maan.core.exception.BadRequestException;
import com.arivoliacademy.maan.core.exception.ConflictException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import feign.Request;
import feign.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class OrchestrationFeignErrorDecoderTest {

    private ObjectMapper objectMapper;
    private OrchestrationFeignErrorDecoder decoder;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        decoder = new OrchestrationFeignErrorDecoder(objectMapper);
    }

    @Test
    void decodeForwardsDownstreamBusinessMessage() throws Exception {
        ErrorResponse body = ErrorResponse.of(
                400,
                "Bad Request",
                "Description is required.",
                "MAAN-400"
        );

        Exception exception = decoder.decode("EcommerceServiceClient#createProduct", response(400, body));

        assertThat(exception).isInstanceOf(BadRequestException.class);
        assertThat(exception.getMessage())
                .isEqualTo("Ecommerce service rejected createProduct: Description is required.");
    }

    @Test
    void decodeForwardsFieldValidationErrors() throws Exception {
        ErrorResponse body = new ErrorResponse(
                400,
                "Bad Request",
                "Validation failed",
                "MAAN-400",
                List.of(new FieldErrorDetail("name", "must not be blank", "")),
                Instant.parse("2026-01-01T00:00:00Z")
        );

        Exception exception = decoder.decode("EcommerceServiceClient#createProduct", response(400, body));

        assertThat(exception).isInstanceOf(BadRequestException.class);
        assertThat(exception.getMessage()).isEqualTo("Ecommerce service rejected createProduct: name: must not be blank");
    }

    @Test
    void decodeForwardsConflictMessage() throws Exception {
        ErrorResponse body = ErrorResponse.of(
                409,
                "Conflict",
                "Slug is already in use.",
                "MAAN-409"
        );

        Exception exception = decoder.decode("EcommerceServiceClient#createProduct", response(409, body));

        assertThat(exception).isInstanceOf(ConflictException.class);
        assertThat(exception.getMessage()).isEqualTo("Ecommerce service rejected createProduct: Slug is already in use.");
    }

    @Test
    void decodeUsesFallbackWhenBodyMissing() throws Exception {
        Exception exception = decoder.decode("EcommerceServiceClient#createProduct", response(400, null));

        assertThat(exception).isInstanceOf(BadRequestException.class);
        assertThat(exception.getMessage())
                .isEqualTo("Ecommerce service rejected createProduct: Request could not be processed.");
    }

    @Test
    void decodeForbiddenAddsReloginHintOnlyForPermissionDenials() throws Exception {
        ErrorResponse body = ErrorResponse.of(
                403,
                "Forbidden",
                "Required permission is missing for this operation.",
                "MAAN-403"
        );

        Exception exception = decoder.decode("EcommerceServiceClient#listAdminProducts", response(403, body));

        assertThat(exception).isInstanceOf(com.arivoliacademy.maan.core.exception.ForbiddenException.class);
        assertThat(exception.getMessage())
                .contains("Ecommerce service rejected listAdminProducts")
                .contains("Sign out and sign in again");
    }

    @Test
    void decodeForbiddenKeepsScopeDenialMessageUnchanged() throws Exception {
        ErrorResponse body = ErrorResponse.of(403, "Forbidden", "Organization scope denied", "MAAN-403");

        Exception exception = decoder.decode("EcommerceServiceClient#getAdminProduct", response(403, body));

        assertThat(exception.getMessage())
                .isEqualTo("Ecommerce service rejected getAdminProduct: Organization scope denied");
    }

    @Test
    void decodeForbiddenKeepsTheDownstreamErrorCode() throws Exception {
        ErrorResponse body = ErrorResponse.of(403, "Forbidden", "Set a new password", "PASSWORD_CHANGE_REQUIRED");

        Exception exception = decoder.decode("AuthServiceClient#signin", response(403, body));

        assertThat(((com.arivoliacademy.maan.core.exception.ForbiddenException) exception).getErrorCode())
                .isEqualTo("PASSWORD_CHANGE_REQUIRED");
    }

    @Test
    void resolveMessageReturnsDefaultForNullBody() {
        assertThat(OrchestrationFeignErrorDecoder.resolveMessage(null, "fallback"))
                .isEqualTo("fallback");
    }

    private Response response(int status, ErrorResponse body) throws Exception {
        byte[] bytes = body == null ? new byte[0] : objectMapper.writeValueAsBytes(body);

        return Response.builder()
                .status(status)
                .request(Request.create(Request.HttpMethod.POST, "/test", Collections.emptyMap(), null, StandardCharsets.UTF_8, null))
                .body(bytes)
                .build();
    }
}
