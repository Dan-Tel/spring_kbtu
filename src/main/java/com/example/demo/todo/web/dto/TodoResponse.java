package com.example.demo.todo.web.dto;

public record TodoResponse(
        Long id,
        String title,
        Boolean completed,
        CategoryResponse category
) {}
