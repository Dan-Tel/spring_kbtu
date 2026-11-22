package com.example.demo.todo.app;

import com.example.demo.events.TodoOutboxRepository;
import com.example.demo.notification.TodoNotifier;
import com.example.demo.todo.domain.Todo;
import com.example.demo.todo.infra.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TodoServiceTest {
    @Mock
    private TodoRepository repository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private TodoEntityMapper mapper;

    @Mock
    private TodoNotifier notifier;

    @Mock
    private TodoOutboxRepository outbox;

    private TodoService service;

    @BeforeEach
    void setUp() {
        service = new TodoService(
                repository,
                categoryRepository,
                mapper,
                List.of(notifier),
                outbox
        );
    }

    @Test
    void createTodo() {
        TodoEntity entity = new TodoEntity("Learn testing", false);
        Todo result = Todo.restore(1L, "Learn testing", false, null);

        when(mapper.toNewEntity(any(Todo.class), isNull()))
                .thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDomain(entity)).thenReturn(result);

        Todo saved = service.create("Learn testing", null);

        assertEquals(1L, saved.getId());
        assertEquals("Learn testing", saved.getTitle());
        assertFalse(saved.isCompleted());

        verify(repository).save(entity);
        verify(notifier).onCreated(result);
    }

    @Test
    void createTodoWithEmptyTitleFails() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.create("", null)
        );

        verifyNoInteractions(repository, notifier);
    }
}
