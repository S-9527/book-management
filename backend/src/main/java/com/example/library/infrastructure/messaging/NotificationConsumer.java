package com.example.library.infrastructure.messaging;

import com.example.library.application.service.NotificationApplicationService;
import com.example.library.domain.event.LibraryEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationConsumer {

    private final NotificationApplicationService notificationApplicationService;

    @RabbitListener(queues = MqConstants.QUEUE)
    public void onLibraryEvent(LibraryEvent event) {
        log.info("Consumed event: type={} refId={} title={}", event.getType(), event.getRefId(), event.getTitle());
        notificationApplicationService.saveFromEvent(event);
    }
}
