package com.example.library.infrastructure.messaging;

public final class MqConstants {

    private MqConstants() {
    }

    public static final String EXCHANGE = "library.events";
    public static final String QUEUE = "library.notifications";
    public static final String BORROW_BINDING = "borrow.#";
}
