package com.example.demo.todo.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateTodoRequest(
        @Schema(description = "Updated todo title", example = "Learn RestClient")
        @NotBlank
        @Size(max = 64)
        String title,

        @Schema(description = "Whether the todo is completed", example = "false")
        @NotNull
        Boolean completed
) {}