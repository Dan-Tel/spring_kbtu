package com.example.demo.external;

public record ExternalTodoPayload(
        Long userId,
        Long id,
        String title,
        Boolean completed
) {}