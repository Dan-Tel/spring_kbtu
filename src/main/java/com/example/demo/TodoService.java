package com.example.demo;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TodoService {

    private final List<Todo> todos = new ArrayList<>();

    public List<Todo> getAll() {
        return todos;
    }

    public Todo getById(Long id) {
        for (Todo todo : todos) {
            if (todo.getId().equals(id)) {
                return todo;
            }
        }

        return null;
    }

    public Todo create(Todo todo) {
        Todo newTodo = new Todo(
                (long) (todos.size() + 1),
                todo.getTitle(),
                false
        );
        todos.add(newTodo);

        return newTodo;
    }

    public Todo update(Long id, Todo newTodo) {
        Todo todo = getById(id);

        if (todo == null) {
            return null;
        }

        todo.setTitle(newTodo.getTitle());
        todo.setCompleted(newTodo.isCompleted());

        return todo;
    }

    public void delete(Long id) {
        todos.removeIf(todo -> todo.getId().equals(id));
    }
}
