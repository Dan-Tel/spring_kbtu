package com.example.demo.todo.infra;

import com.example.demo.todo.domain.CategoryInfo;
import com.example.demo.todo.domain.Todo;
import org.springframework.stereotype.Component;

@Component
public class TodoEntityMapper {
    public Todo toDomain(TodoEntity entity) {
        CategoryEntity c = entity.getCategory();

        CategoryInfo category = c == null
                ? null
                : new CategoryInfo(c.getId(), c.getName());

        return Todo.restore(
                entity.getId(),
                entity.getTitle(),
                entity.isCompleted(),
                category
        );
    }

    public TodoEntity toNewEntity(Todo todo, CategoryEntity category) {
        TodoEntity entity = new TodoEntity(
                todo.getTitle(),
                todo.isCompleted()
        );

        entity.setCategory(category);
        return entity;
    }

    public void updateEntity(Todo todo, TodoEntity entity) {
        entity.setTitle(todo.getTitle());
        entity.setCompleted(todo.isCompleted());
    }
}
