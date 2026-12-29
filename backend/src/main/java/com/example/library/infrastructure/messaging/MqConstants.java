package com.example.library.infrastructure.messaging;

/**
 * 消息通道细节（routing key），仅基础设施层感知。
 */
public final class MqConstants {

    private MqConstants() {
    }

    public static final String EXCHANGE = "library.events";
    public static final String QUEUE = "library.notifications";
    public static final String BORROW_BINDING = "borrow.#";
    public static final String BORROW_CREATED = "borrow.created";
    public static final String BORROW_RETURNED = "borrow.returned";
    public static final String BORROW_OVERDUE = "borrow.overdue";
}
