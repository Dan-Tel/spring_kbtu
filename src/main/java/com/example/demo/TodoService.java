package com.example.demo;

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
        return repository.findById(id);
    }

    public Todo create(Todo request) {
        Todo todo = new Todo(
            nextId++,
            request.getTitle(),
            false
        );

        repository.save(todo);

        for (TodoNotifier notifier : notifiers) {
            notifier.onCreated(todo);
        }

        return todo;
    }

    public Todo update(Long id, Todo request) {
        Todo existing = repository.findById(id);

        if (existing == null) {
            return null;
        }

        existing.setTitle(request.getTitle());
        existing.setCompleted(request.isCompleted());

        return repository.save(existing);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}