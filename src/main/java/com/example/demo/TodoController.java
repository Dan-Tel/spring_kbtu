package com.example.demo;

import com.example.demo.dto.CreateTodoRequest;
import com.example.demo.dto.TodoResponse;
import com.example.demo.dto.UpdateTodoRequest;
import jakarta.validation.Valid;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/v1/todos")
public class TodoController {
    private final TodoService todoService;

    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }

    @GetMapping
    public PagedModel<TodoResponse> getAll(
            @RequestParam(required = false) Boolean completed,
            @RequestParam(required = false) String title,
            @PageableDefault(size = 20, sort = "id") Pageable pageable
    ) {
        return new PagedModel<>(
                todoService.getAll(completed, title, pageable).map(TodoResponse::from)
        );
    }

    @GetMapping("/{id}")
    public TodoResponse getById(@PathVariable Long id) {
        return TodoResponse.from(todoService.getById(id));
    }

    @PostMapping
    public ResponseEntity<TodoResponse> create(@RequestBody @Valid CreateTodoRequest request, UriComponentsBuilder uri) {
        TodoResponse response = TodoResponse.from(todoService.create(request));

        URI location = uri
                .path("/api/v1/todos/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity
                .created(location)
                .body(response);
    }

    @PutMapping("/{id}")
    public TodoResponse update(
            @PathVariable Long id,
            @RequestBody @Valid UpdateTodoRequest request
    ) {
        return TodoResponse.from(todoService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        todoService.delete(id);

        return ResponseEntity.noContent().build();
    }
}