package com.example.demo;

import com.example.demo.dto.CreateTodoRequest;
import com.example.demo.dto.UpdateTodoRequest;
import com.example.demo.exception.TodoNotFoundException;
import com.example.demo.notification.TodoNotifier;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.TodoRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TodoService {
    private final TodoRepository repository;
    private final CategoryRepository categoryRepository;
    private final List<TodoNotifier> notifiers;

    public TodoService(
        TodoRepository repository,
        CategoryRepository categoryRepository,
        List<TodoNotifier> notifiers
    ) {
        this.repository = repository;
        this.categoryRepository = categoryRepository;
        this.notifiers = notifiers;
    }

    @Transactional(readOnly = true)
    public Page<Todo> getAll(Boolean completed, String title, Pageable pageable) {
        if (title != null && !title.isBlank()) {
            return repository.searchByTitle(
                    title.trim(), completed, pageable
            );
        }

        if (completed != null) {
            return repository.findByCompleted(completed, pageable);
        }

        return repository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Todo getById(Long id) {
        Todo todo = repository.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));

        if (todo == null) {
            throw new TodoNotFoundException(id);
        }

        return todo;
    }

    @Transactional
    public Todo create(CreateTodoRequest request) {
        Todo todo = new Todo(
            request.title(),
            false
        );

        if (request.categoryId() != null) {
            Category category = categoryRepository
                    .findById(request.categoryId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Category not found"
                    ));

            todo.setCategory(category);
        }

        repository.save(todo);

        for (TodoNotifier notifier : notifiers) {
            notifier.onCreated(todo);
        }

        return todo;
    }

    @Transactional
    public Todo update(Long id, UpdateTodoRequest request) {
        Todo existing = getById(id);

        existing.setTitle(request.title());
        existing.setCompleted(request.completed());

        return existing;
    }

    @Transactional
    public void delete(Long id) {
        getById(id);
        repository.deleteById(id);
    }
}