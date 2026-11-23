package com.example.demo.todo.app;

import com.example.demo.events.TodoCreated;
import com.example.demo.events.TodoOutboxRepository;
import com.example.demo.exception.TodoNotFoundException;
import com.example.demo.notification.TodoNotifier;
import com.example.demo.todo.domain.CategoryInfo;
import com.example.demo.todo.domain.Todo;
import com.example.demo.todo.infra.CategoryEntity;
import com.example.demo.todo.infra.CategoryRepository;
import com.example.demo.todo.infra.TodoEntity;
import com.example.demo.todo.infra.TodoEntityMapper;
import com.example.demo.todo.infra.TodoRepository;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class TodoService {
    private final TodoRepository repository;
    private final CategoryRepository categoryRepository;
    private final TodoEntityMapper mapper;
    private final List<TodoNotifier> notifiers;
    private final TodoOutboxRepository outbox;

    public TodoService(
            TodoRepository repository,
            CategoryRepository categoryRepository,
            TodoEntityMapper mapper,
            List<TodoNotifier> notifiers,
            TodoOutboxRepository outbox
    ) {
        this.repository = repository;
        this.categoryRepository = categoryRepository;
        this.mapper = mapper;
        this.notifiers = notifiers;
        this.outbox = outbox;
    }

    @Transactional(readOnly = true)
    public Page<Todo> getAll(Boolean completed, String title, Pageable pageable) {
        Page<TodoEntity> entities;

        if (title != null && !title.isBlank()) {
            entities = repository.searchByTitle(title.trim(), completed, pageable);
        } else if (completed != null) {
            entities = repository.findByCompletedWithCategory(completed, pageable);
        } else {
            entities = repository.findAllWithCategory(pageable);
        }

        return entities.map(mapper::toDomain);
    }

    @Cacheable(cacheNames = "todoById", key = "#id")
    @Transactional(readOnly = true)
    public TodoDetails getById(Long id) {
        return TodoDetails.from(
                mapper.toDomain(findEntity(id))
        );
    }

    @Transactional
    public Todo create(String title, Long categoryId) {
        CategoryEntity categoryEntity = null;
        CategoryInfo categoryInfo = null;

        if (categoryId != null) {
            categoryEntity = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Category not found"
                    ));

            categoryInfo = new CategoryInfo(
                    categoryEntity.getId(),
                    categoryEntity.getName()
            );
        }

        Todo todo = Todo.create(title, categoryInfo);
        TodoEntity saved = repository.save(
                mapper.toNewEntity(todo, categoryEntity)
        );

        Todo result = mapper.toDomain(saved);

        outbox.append(new TodoCreated(
                UUID.randomUUID(),
                result.getId(),
                result.getTitle(),
                Instant.now()
        ));

        for (TodoNotifier notifier : notifiers) {
            notifier.onCreated(result);
        }

        return result;
    }

    @CacheEvict(cacheNames = "todoById", key = "#id")
    @Transactional
    public Todo update(Long id, String title, boolean completed) {
        TodoEntity entity = findEntity(id);

        Todo todo = mapper.toDomain(entity);
        todo.update(title, completed);

        mapper.updateEntity(todo, entity);

        return mapper.toDomain(entity);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @CacheEvict(cacheNames = "todoById", key = "#id")
    @Transactional
    public void delete(Long id) {
        findEntity(id);
        repository.deleteById(id);
    }

    private TodoEntity findEntity(Long id) {
        return repository.findByIdWithCategory(id)
                .orElseThrow(() -> new TodoNotFoundException(id));
    }
}
