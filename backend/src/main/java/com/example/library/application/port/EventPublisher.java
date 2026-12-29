package com.example.library.application.port;

/**
 * 出站端口：发布领域事件。routingKey 仅为消息通道路由，领域事件本身不感知。
 */
public interface EventPublisher {

    void publish(String routingKey, Object event);
}
