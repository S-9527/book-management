package com.example.library.infrastructure.messaging;

import com.example.library.application.service.NotificationApplicationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationConsumer {

    private final NotificationApplicationService notificationApplicationService;
    private final MessageConverter messageConverter;

    @RabbitListener(queues = MqConstants.QUEUE)
    public void onDomainEvent(Message message) {
        Object event = messageConverter.fromMessage(message);
        log.info("Consumed event: type={}", event.getClass().getSimpleName());
        notificationApplicationService.saveFromEvent(event);
    }
}
