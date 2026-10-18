package com.example.demo.todo.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateTodoRequest(
        @NotBlank
        @Size(max=64)
        String title,

        @Positive
        Long categoryId
) {
}
