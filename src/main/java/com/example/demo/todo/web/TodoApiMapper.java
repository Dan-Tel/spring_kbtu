package com.example.demo.todo.web;

import com.example.demo.todo.domain.CategoryInfo;
import com.example.demo.todo.domain.Todo;
import com.example.demo.todo.web.dto.CategoryResponse;
import com.example.demo.todo.web.dto.TodoResponse;

import org.springframework.stereotype.Component;

@Component
public class TodoApiMapper {
    public TodoResponse toResponse(Todo todo) {
        CategoryInfo c = todo.getCategory();

        CategoryResponse category = c == null
                ? null
                : new CategoryResponse(c.id(), c.name());

        return new TodoResponse(
                todo.getId(),
                todo.getTitle(),
                todo.isCompleted(),
                category
        );
    }
}
