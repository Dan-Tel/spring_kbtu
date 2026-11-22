package com.example.demo.events;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class TodoCreatedConsumer {
    private static final Logger log =
            LoggerFactory.getLogger(TodoCreatedConsumer.class);

    private final JdbcTemplate jdbc;

    public TodoCreatedConsumer(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @KafkaListener(
            topics = TodoEventsProducer.TOPIC,
            groupId = "todo-audit-service"
    )
    @Transactional
    public void on(TodoCreated event) {

        if (event.eventId() == null
                || event.todoId() == null
                || event.todoId() <= 0
                || event.title() == null
                || event.title().isBlank()
                || event.title().length() > 64) {

            throw new InvalidTodoEventException(
                    "Invalid TodoCreated event: " + event
            );
        }

        int inserted = jdbc.update("""
                INSERT INTO processed_events (event_id)
                VALUES (?)
                ON CONFLICT DO NOTHING
                """, event.eventId());

        if (inserted == 0) {
            log.info(
                    "Duplicate TodoCreated skipped: {}",
                    event.eventId()
            );
            return;
        }

        jdbc.update("""
                INSERT INTO todo_event_audit(
                    event_id, todo_id, title
                )
                VALUES (?, ?, ?)
                """,
                event.eventId(),
                event.todoId(),
                event.title()
        );

        log.info(
                "Consumed TodoCreated eventId={} todoId={}",
                event.eventId(),
                event.todoId()
        );
    }
}