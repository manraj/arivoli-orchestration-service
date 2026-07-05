package com.arivoliacademy.orchestration.client.decoder;

import com.arivoliacademy.maan.core.exception.BadRequestException;
import com.arivoliacademy.maan.core.exception.ConflictException;
import com.arivoliacademy.maan.core.exception.ForbiddenException;
import com.arivoliacademy.maan.core.exception.ResourceNotFoundException;
import com.arivoliacademy.maan.core.exception.UnauthorizedException;
import com.arivoliacademy.orchestration.exception.DownstreamServiceUnavailableException;
import feign.Response;
import feign.codec.ErrorDecoder;

public class OrchestrationFeignErrorDecoder implements ErrorDecoder {

    private final ErrorDecoder defaultDecoder = new Default();

    @Override
    public Exception decode(String methodKey, Response response) {
        int status = response.status();
        if (status == 503 || status == 502 || status == 504 || status == 0) {
            return new DownstreamServiceUnavailableException(resolveServiceName(methodKey));
        }
        return switch (status) {
            case 400 -> new BadRequestException("Request could not be processed.");
            case 401 -> new UnauthorizedException("Authentication is required.");
            case 403 -> new ForbiddenException("You are not allowed to perform this action.");
            case 404 -> new ResourceNotFoundException("Requested resource was not found.");
            case 409 -> new ConflictException("Request could not be completed due to a conflict.");
            default -> defaultDecoder.decode(methodKey, response);
        };
    }

    private String resolveServiceName(String methodKey) {
        if (methodKey.startsWith("AuthServiceClient")) {
            return "Authentication service";
        }
        if (methodKey.startsWith("UserServiceClient")) {
            return "User profile service";
        }
        return "Downstream service";
    }
}
