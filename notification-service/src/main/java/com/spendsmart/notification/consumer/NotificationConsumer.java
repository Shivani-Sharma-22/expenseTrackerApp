package com.spendsmart.notification.consumer;

import org.springframework.stereotype.Component;

@Component
public class NotificationConsumer {

    @org.springframework.amqp.rabbit.annotation.RabbitListener(queues = "expense_queue")
    public void consume(String message) {
        System.out.println(" CloudAMQP se message aaya: " + message);
    }
}
