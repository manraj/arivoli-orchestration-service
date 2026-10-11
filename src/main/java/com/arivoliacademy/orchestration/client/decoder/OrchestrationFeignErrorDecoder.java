package com.arivoliacademy.orchestration.client.decoder;



import com.arivoliacademy.maan.core.api.ErrorResponse;

import com.arivoliacademy.maan.core.api.FieldErrorDetail;

import com.arivoliacademy.maan.core.constants.MaanConstants;

import com.arivoliacademy.maan.core.exception.BadRequestException;

import com.arivoliacademy.maan.core.exception.ConflictException;

import com.arivoliacademy.maan.core.exception.ForbiddenException;

import com.arivoliacademy.maan.core.exception.ResourceNotFoundException;

import com.arivoliacademy.maan.core.exception.UnauthorizedException;

import com.arivoliacademy.orchestration.exception.DownstreamServiceUnavailableException;

import com.fasterxml.jackson.databind.ObjectMapper;

import feign.Response;

import feign.codec.ErrorDecoder;

import org.slf4j.Logger;

import org.slf4j.LoggerFactory;



import java.io.IOException;

import java.io.InputStream;

import java.nio.charset.StandardCharsets;

import java.util.List;

import java.util.stream.Collectors;



/**

 * Maps downstream Maan {@link ErrorResponse} bodies to orchestration exceptions so clients

 * receive the original validation/business messages instead of generic placeholders.

 */

public class OrchestrationFeignErrorDecoder implements ErrorDecoder {



    private static final Logger log = LoggerFactory.getLogger(OrchestrationFeignErrorDecoder.class);



    private final ErrorDecoder defaultDecoder = new Default();

    private final ObjectMapper objectMapper;



    public OrchestrationFeignErrorDecoder(ObjectMapper objectMapper) {

        this.objectMapper = objectMapper;

    }



    @Override

    public Exception decode(String methodKey, Response response) {

        int status = response.status();

        String serviceName = resolveServiceName(methodKey);

        String operation = shortenMethodKey(methodKey);



        if (status == 503 || status == 502 || status == 504 || status == 0) {

            log.error("Downstream {} unavailable for {} (HTTP {})", serviceName, operation, status);

            return new DownstreamServiceUnavailableException(serviceName);

        }



        ErrorResponse downstream = readErrorResponse(response);

        String downstreamMessage = resolveMessage(downstream, null);



        if (status >= 400) {

            log.warn(

                    "Downstream {} returned HTTP {} for {}: {}",

                    serviceName,

                    status,

                    operation,

                    downstreamMessage != null ? downstreamMessage : "(empty body)"

            );

        }



        return switch (status) {

            case 400 -> new BadRequestException(

                    prefixDownstreamMessage(serviceName, operation, downstreamMessage, "Request could not be processed."),

                    errorCode(downstream, MaanConstants.ERROR_BAD_REQUEST)

            );

            case 401 -> new UnauthorizedException(

                    prefixDownstreamMessage(serviceName, operation, downstreamMessage, "Authentication is required.")

            );

            case 403 -> new ForbiddenException(

                    formatForbiddenMessage(serviceName, operation, downstreamMessage),

                    errorCode(downstream, MaanConstants.ERROR_FORBIDDEN)

            );

            case 404 -> new ResourceNotFoundException(

                    prefixDownstreamMessage(serviceName, operation, downstreamMessage, "Requested resource was not found.")

            );

            case 409 -> new ConflictException(

                    prefixDownstreamMessage(serviceName, operation, downstreamMessage, "Request could not be completed due to a conflict."),

                    errorCode(downstream, MaanConstants.ERROR_CONFLICT)

            );

            default -> defaultDecoder.decode(methodKey, response);

        };

    }



    private ErrorResponse readErrorResponse(Response response) {

        if (response.body() == null) {

            return null;

        }

        try (InputStream inputStream = response.body().asInputStream()) {

            String body = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);

            if (body.isBlank()) {

                return null;

            }

            return objectMapper.readValue(body, ErrorResponse.class);

        } catch (IOException exception) {

            log.debug("Could not parse downstream error response body", exception);

            return null;

        }

    }



    static String resolveMessage(ErrorResponse downstream, String defaultMessage) {

        if (downstream == null) {

            return defaultMessage;

        }



        List<FieldErrorDetail> fieldErrors = downstream.fieldErrors();

        if (fieldErrors != null && !fieldErrors.isEmpty()) {

            String fieldSummary = fieldErrors.stream()

                    .map(OrchestrationFeignErrorDecoder::formatFieldError)

                    .collect(Collectors.joining("; "));

            if (fieldSummary.isBlank()) {

                return firstNonBlank(downstream.message(), defaultMessage);

            }

            String downstreamMessage = downstream.message();

            if (downstreamMessage != null

                    && !downstreamMessage.isBlank()

                    && !"Validation failed".equalsIgnoreCase(downstreamMessage.trim())) {

                return downstreamMessage + " " + fieldSummary;

            }

            return fieldSummary;

        }



        return firstNonBlank(downstream.message(), defaultMessage);

    }



    static String formatForbiddenMessage(String serviceName, String operation, String downstreamMessage) {

        String base = prefixDownstreamMessage(

                serviceName,

                operation,

                downstreamMessage,

                "Access denied by downstream service."

        );

        if (isRoleOrPermissionDenial(downstreamMessage)) {

            return base + " Sign out and sign in again if roles or permissions were recently granted.";

        }

        return base;

    }



    private static boolean isRoleOrPermissionDenial(String downstreamMessage) {

        return downstreamMessage != null

                && (downstreamMessage.contains("Required role is missing")

                || downstreamMessage.contains("Required permission is missing"));

    }



    static String prefixDownstreamMessage(

            String serviceName,

            String operation,

            String downstreamMessage,

            String fallback

    ) {

        String detail = firstNonBlank(downstreamMessage, fallback);

        return serviceName + " rejected " + operation + ": " + detail;

    }



    private static String formatFieldError(FieldErrorDetail error) {

        if (error.field() != null && !error.field().isBlank()) {

            return error.field() + ": " + error.message();

        }

        return error.message();

    }



    private static String errorCode(ErrorResponse downstream, String defaultCode) {

        if (downstream != null && downstream.code() != null && !downstream.code().isBlank()) {

            return downstream.code();

        }

        return defaultCode;

    }



    private static String firstNonBlank(String primary, String fallback) {

        if (primary != null && !primary.isBlank()) {

            return primary.trim();

        }

        return fallback;

    }



    private String resolveServiceName(String methodKey) {

        if (methodKey.startsWith("AuthServiceClient")) {

            return "Authentication service";

        }

        if (methodKey.startsWith("UserServiceClient")) {

            return "User profile service";

        }

        if (methodKey.startsWith("EcommerceServiceClient")) {

            return "Ecommerce service";

        }

        if (methodKey.startsWith("OrganizationServiceClient")) {

            return "Organization service";

        }

        return "Downstream service";

    }



    static String shortenMethodKey(String methodKey) {

        if (methodKey == null || methodKey.isBlank()) {

            return "unknown operation";

        }

        int hashIndex = methodKey.indexOf('#');

        if (hashIndex >= 0 && hashIndex < methodKey.length() - 1) {

            return methodKey.substring(hashIndex + 1);

        }

        return methodKey;

    }

}


