package com.example.library.domain.exception;

import lombok.Getter;

@Getter
public class DomainException extends RuntimeException {

    private final int code;

    public DomainException(String message) {
        this(400, message);
    }

    public DomainException(int code, String message) {
        super(message);
        this.code = code;
    }
}
