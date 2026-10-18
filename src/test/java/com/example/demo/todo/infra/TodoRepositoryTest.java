package com.example.demo.todo.infra;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;

import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
@Testcontainers
class TodoRepositoryTest {
    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:16-alpine");

    @Autowired
    private TodoRepository todoRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    void saveAndFindTodoWithCategory() {
        CategoryEntity category =
                categoryRepository.save(new CategoryEntity("Test Category"));

        TodoEntity todo = new TodoEntity("Test Todo", false);
        todo.setCategory(category);

        TodoEntity saved = todoRepository.saveAndFlush(todo);

        TodoEntity found = todoRepository
                .findByIdWithCategory(saved.getId())
                .orElseThrow();

        assertEquals("Test Todo", found.getTitle());
        assertFalse(found.isCompleted());
        assertEquals("Test Category", found.getCategory().getName());
    }
}
