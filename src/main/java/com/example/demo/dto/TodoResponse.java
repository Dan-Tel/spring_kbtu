package com.example.demo.dto;

import com.example.demo.Todo;

public record TodoResponse(
        Long id,
        String title,
        Boolean completed,
        CategoryResponse category
) {
    public static TodoResponse from(Todo todo) {
        return new TodoResponse(
                todo.getId(),
                todo.getTitle(),
                todo.isCompleted(),
                todo.getCategory() == null
                        ? null
                        : CategoryResponse.from(todo.getCategory())
        );
    }
}