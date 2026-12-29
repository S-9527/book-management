package com.example.library.infrastructure.messaging;

import com.example.library.application.port.EventPublisher;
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
    public void publish(String routingKey, Object event) {
        log.info("Publishing event [{}] type={}", routingKey, event.getClass().getSimpleName());
        rabbitTemplate.convertAndSend(MqConstants.EXCHANGE, routingKey, event);
    }
}
