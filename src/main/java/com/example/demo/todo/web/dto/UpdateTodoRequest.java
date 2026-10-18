package com.example.demo.todo.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateTodoRequest(
        @NotBlank
        @Size(max=64)
        String title,

        @NotNull
        Boolean completed
) {
}
