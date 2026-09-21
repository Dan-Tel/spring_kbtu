package com.example.demo.repository;

import com.example.demo.Todo;
import java.util.List;

public interface TodoRepository {
    List<Todo> findAll();
    Todo findById(Long id);
    Todo save(Todo todo);
    void deleteById(Long id);
}