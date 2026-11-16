package com.example.demo.todo.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateTodoRequest(
        @Schema(description = "Todo title", example = "Learn Swagger")
        @NotBlank
        @Size(max = 64)
        String title,

        @Schema(description = "Optional category ID", example = "1")
        @Positive
        Long categoryId
) {}