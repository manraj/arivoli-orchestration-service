package com.arivoliacademy.orchestration.exception;

import com.arivoliacademy.maan.core.exception.MaanException;
import org.springframework.http.HttpStatus;

public class DownstreamServiceUnavailableException extends MaanException {

    private static final String ERROR_CODE = "ORCH-SERVICE-503";

    public DownstreamServiceUnavailableException(String serviceName) {
        super(serviceName + " is currently unavailable. Please try again later.", ERROR_CODE, HttpStatus.SERVICE_UNAVAILABLE.value());
    }
}
