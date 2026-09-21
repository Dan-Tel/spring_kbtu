
package com.example.demo;

import com.example.demo.notification.ConsoleTodoNotifier;
import com.example.demo.notification.TodoNotifier;
import com.example.demo.repository.InMemoryTodoRepository;
import com.example.demo.repository.TodoRepository;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TodoServiceTest {
    @Test
    void testDependencyInjection() {
        TodoRepository repository = new InMemoryTodoRepository();

        TodoNotifier notifier = new ConsoleTodoNotifier() {
            @Override
            public void onCreated(Todo todo) {
                System.out.println(
                        "Test notification: " + todo.getTitle()
                );
            }
        };

        TodoService service = new TodoService(
                repository, List.of(notifier)
        );

        Todo created = service.create(
                new Todo(null, "Learn Dependency Injection", false)
        );

        assertEquals("Learn Dependency Injection", created.getTitle());
        assertEquals(1L, created.getId());
        assertEquals(created, repository.findById(created.getId()));
    }
}