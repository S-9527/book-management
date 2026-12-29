package com.example.library.mq;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class LibraryEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publish(String routingKey, LibraryEvent event) {
        log.info("Publishing event [{}] {} refId={}", routingKey, event.getType(), event.getRefId());
        rabbitTemplate.convertAndSend(MqConstants.EXCHANGE, routingKey, event);
    }
}
