package com.example.library.common;

public class NotFoundException extends BusinessException {

    public NotFoundException(String message) {
        super(404, message);
    }
}
