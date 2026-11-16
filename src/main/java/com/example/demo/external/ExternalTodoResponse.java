package com.example.demo.external;

import io.swagger.v3.oas.annotations.media.Schema;

public record ExternalTodoResponse(
        @Schema(example = "1")
        Long id,

        @Schema(description = "Null when external service is unavailable")
        String title,

        @Schema(description = "Null when external service is unavailable")
        Boolean completed,

        @Schema(description = "False when fallback is used")
        boolean available,

        @Schema(description = "Reason for unavailability")
        String message
) {
    public static ExternalTodoResponse from(ExternalTodoPayload todo) {
        return new ExternalTodoResponse(
                todo.id(),
                todo.title(),
                todo.completed(),
                true,
                null
        );
    }

    public static ExternalTodoResponse unavailable(long id) {
        return new ExternalTodoResponse(
                id,
                null,
                null,
                false,
                "External todo service is temporarily unavailable"
        );
    }
}