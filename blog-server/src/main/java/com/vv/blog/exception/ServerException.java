package com.vv.blog.exception;

import lombok.Getter;

import java.util.Optional;

/**
 * 抽象异常基类
 */
@Getter
public abstract class ServerException extends RuntimeException {

    public final String errorCode;

    public final String errorMessage;

    public ServerException(String message, Throwable throwable, IErrorCode errorCode) {
        super(message, throwable);
        this.errorCode = errorCode.code();
        this.errorMessage = Optional.ofNullable(message)
                .filter(s -> !s.isEmpty())
                .orElse(errorCode.message());
    }
}
