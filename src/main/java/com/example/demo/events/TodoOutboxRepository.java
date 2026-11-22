package com.example.demo.events;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;

@Repository
public class TodoOutboxRepository {
    private final JdbcTemplate jdbc;

    public TodoOutboxRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void append(TodoCreated event) {
        jdbc.update("""
                INSERT INTO todo_outbox(
                    event_id, todo_id, title, occurred_at
                )
                VALUES (?, ?, ?, ?)
                """,
                event.eventId(),
                event.todoId(),
                event.title(),
                Timestamp.from(event.occurredAt())
        );
    }
}