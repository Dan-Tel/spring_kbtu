package com.example.demo;

import com.example.demo.dto.CreateTodoRequest;
import com.example.demo.dto.UpdateTodoRequest;
import com.example.demo.exception.TodoNotFoundException;
import com.example.demo.notification.TodoNotifier;
import com.example.demo.repository.TodoRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TodoService {
    private final TodoRepository repository;
    private final List<TodoNotifier> notifiers;
    private long nextId = 1;

    public TodoService(
        TodoRepository repository,
        List<TodoNotifier> notifiers
    ) {
        this.repository = repository;
        this.notifiers = notifiers;
    }

    public List<Todo> getAll() {
        return repository.findAll();
    }

    public Todo getById(Long id) {
        Todo todo = repository.findById(id);

        if (todo == null) {
            throw new TodoNotFoundException(id);
        }

        return todo;
    }

    public Todo create(CreateTodoRequest request) {
        Todo todo = new Todo(
            nextId++,
            request.title(),
            false
        );

        repository.save(todo);

        for (TodoNotifier notifier : notifiers) {
            notifier.onCreated(todo);
        }

        return todo;
    }

    public Todo update(Long id, UpdateTodoRequest request) {
        Todo existing = getById(id);

        existing.setTitle(request.title());
        existing.setCompleted(request.completed());

        return repository.save(existing);
    }

    public void delete(Long id) {
        getById(id);
        repository.deleteById(id);
    }
}