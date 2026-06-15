package com.vv.blog.exception;

import lombok.Getter;

import java.util.Optional;

/**
 * 业务异常
 */
@Getter
public class ServiceException extends RuntimeException {

    public final String errorCode;

    public final String errorMessage;

    public ServiceException(String message, Throwable throwable, IErrorCode errorCode) {
        super(message, throwable);
        this.errorCode = errorCode.code();
        this.errorMessage = Optional.ofNullable(message)
                .filter(s -> !s.isEmpty())
                .orElse(errorCode.message());
    }

    public ServiceException(IErrorCode errorCode) {
        this(null, null, errorCode);
    }

    public ServiceException(String message, IErrorCode errorCode) {
        this(message, null, errorCode);
    }
}
