package com.example.library.infrastructure.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    @Bean
    public TopicExchange libraryExchange() {
        return new TopicExchange(MqConstants.EXCHANGE, true, false);
    }

    @Bean
    public Queue notificationQueue() {
        return new Queue(MqConstants.QUEUE, true);
    }

    @Bean
    public Binding borrowBinding(Queue notificationQueue, TopicExchange libraryExchange) {
        return BindingBuilder.bind(notificationQueue).to(libraryExchange).with(MqConstants.BORROW_BINDING);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        JacksonJsonMessageConverter converter = new JacksonJsonMessageConverter();
        converter.getJavaTypeMapper().addTrustedPackages("com.example.library.domain.event");
        return converter;
    }
}
