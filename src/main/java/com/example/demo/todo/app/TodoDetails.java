
package com.example.demo.todo.app;

import com.example.demo.todo.domain.CategoryInfo;
import com.example.demo.todo.domain.Todo;

public record TodoDetails(
        Long id,
        String title,
        boolean completed,
        CategoryInfo category
) {
    public static TodoDetails from(Todo todo) {
        return new TodoDetails(
                todo.getId(),
                todo.getTitle(),
                todo.isCompleted(),
                todo.getCategory()
        );
    }
}
