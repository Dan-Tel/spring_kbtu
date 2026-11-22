package com.example.demo.events;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
public class TodoEventsProducer {
    public static final String TOPIC = "todos.created";

    private final KafkaTemplate<String, TodoCreated> kafka;

    public TodoEventsProducer(
            KafkaTemplate<String, TodoCreated> kafka
    ) {
        this.kafka = kafka;
    }

    public CompletableFuture<SendResult<String, TodoCreated>> publish(
            TodoCreated event
    ) {
        return kafka.send(
                TOPIC,
                String.valueOf(event.todoId()),
                event
        );
    }
}