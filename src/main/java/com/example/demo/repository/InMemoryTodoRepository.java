package com.example.demo.repository;

import com.example.demo.Todo;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class InMemoryTodoRepository implements TodoRepository {
    private final List<Todo> todos = new ArrayList<>();

    @Override
    public List<Todo> findAll() {
        return todos;
    }

    @Override
    public Todo findById(Long id) {
        for (Todo todo : todos) {
            if (todo.getId().equals(id)) {
                return todo;
            }
        }

        return null;
    }

    @Override
    public Todo save(Todo todo) {
        for (int i = 0; i < todos.size(); i++) {
            if (todos.get(i).getId().equals(todo.getId())) {
                todos.set(i, todo);
                return todo;
            }
        }

        todos.add(todo);
        return todo;
    }

    @Override
    public void deleteById(Long id) {
        for (int i = 0; i < todos.size(); i++) {
            if (todos.get(i).getId().equals(id)) {
                todos.remove(i);
                return;
            }
        }
    }
}