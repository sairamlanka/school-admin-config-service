package com.school_admin_config_service.exception;

import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ErrorResponse {

    private String errorCode;
    private String message;
    private LocalDateTime timestamp;
}
