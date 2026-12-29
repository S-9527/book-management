package com.example.library.application.port;

import com.example.library.domain.event.LibraryEvent;

/**
 * 出站端口：发布领域事件。
 */
public interface EventPublisher {

    void publish(String routingKey, LibraryEvent event);
}
