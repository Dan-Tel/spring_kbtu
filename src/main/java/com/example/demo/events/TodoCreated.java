package com.example.demo.events;

import java.time.Instant;
import java.util.UUID;

public record TodoCreated(
        UUID eventId,
        Long todoId,
        String title,
        Instant occurredAt
) {}