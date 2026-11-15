
package com.example.demo.todo.web;

import com.example.demo.todo.app.TodoDetails;
import com.example.demo.todo.domain.CategoryInfo;
import com.example.demo.todo.domain.Todo;
import com.example.demo.todo.web.dto.CategoryResponse;
import com.example.demo.todo.web.dto.TodoResponse;

import org.springframework.stereotype.Component;

@Component
public class TodoApiMapper {
    public TodoResponse toResponse(Todo todo) {
        return toResponse(
                todo.getId(),
                todo.getTitle(),
                todo.isCompleted(),
                todo.getCategory()
        );
    }

    public TodoResponse toResponse(TodoDetails details) {
        return toResponse(
                details.id(),
                details.title(),
                details.completed(),
                details.category()
        );
    }

    private TodoResponse toResponse(
            Long id,
            String title,
            boolean completed,
            CategoryInfo categoryInfo
    ) {
        CategoryResponse category = categoryInfo == null
                ? null
                : new CategoryResponse(
                categoryInfo.id(),
                categoryInfo.name()
        );

        return new TodoResponse(
                id,
                title,
                completed,
                category
        );
    }
}