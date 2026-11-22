package com.example.demo.events;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Component
public class TodoOutboxRelay {
    private static final Logger log =
            LoggerFactory.getLogger(TodoOutboxRelay.class);

    private final JdbcTemplate jdbc;
    private final TodoEventsProducer producer;

    public TodoOutboxRelay(
            JdbcTemplate jdbc,
            TodoEventsProducer producer
    ) {
        this.jdbc = jdbc;
        this.producer = producer;
    }

    @Scheduled(fixedDelayString = "${app.outbox.poll-delay-ms:1000}")
    @Transactional
    public void relay() {

        List<TodoCreated> pending = jdbc.query("""
                SELECT event_id, todo_id, title, occurred_at
                FROM todo_outbox
                WHERE published_at IS NULL
                ORDER BY occurred_at
                LIMIT 50
                FOR UPDATE SKIP LOCKED
                """,
                (rs, rowNum) -> new TodoCreated(
                        rs.getObject("event_id", UUID.class),
                        rs.getLong("todo_id"),
                        rs.getString("title"),
                        rs.getTimestamp("occurred_at").toInstant()
                )
        );

        for (TodoCreated event : pending) {

            producer.publish(event).join();

            jdbc.update("""
                    UPDATE todo_outbox
                    SET published_at = now()
                    WHERE event_id = ?
                    """, event.eventId());

            log.info(
                    "Published TodoCreated eventId={} todoId={}",
                    event.eventId(),
                    event.todoId()
            );
        }
    }
}