package com.example.library.infrastructure.messaging;

import com.example.library.application.port.EventPublisher;
import com.example.library.domain.event.LibraryEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class RabbitEventPublisher implements EventPublisher {

    private final RabbitTemplate rabbitTemplate;

    @Override
    public void publish(String routingKey, LibraryEvent event) {
        log.info("Publishing event [{}] {} refId={}", routingKey, event.getType(), event.getRefId());
        rabbitTemplate.convertAndSend(MqConstants.EXCHANGE, routingKey, event);
    }
}
