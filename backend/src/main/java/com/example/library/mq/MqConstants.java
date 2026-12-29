package com.example.library.mq;

public final class MqConstants {

    private MqConstants() {
    }

    public static final String EXCHANGE = "library.events";
    public static final String QUEUE = "library.notifications";
    public static final String BORROW_ROUTING_KEY = "borrow.created";
    public static final String RETURN_ROUTING_KEY = "borrow.returned";
    public static final String OVERDUE_ROUTING_KEY = "borrow.overdue";
    public static final String BORROW_BINDING = "borrow.#";
}
