package com.example.demo.todo.web;

import com.example.demo.todo.app.TodoService;
import com.example.demo.todo.web.dto.CreateTodoRequest;
import com.example.demo.todo.web.dto.TodoResponse;
import com.example.demo.todo.web.dto.UpdateTodoRequest;

import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/todos")
public class TodoController {
    private final TodoService service;
    private final TodoApiMapper mapper;

    public TodoController(TodoService service, TodoApiMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public PagedModel<TodoResponse> getAll(
            @RequestParam(required = false) Boolean completed,
            @RequestParam(required = false) String title,
            @PageableDefault(size = 20, sort = "id") Pageable pageable
    ) {
        return new PagedModel<>(
                service.getAll(completed, title, pageable)
                        .map(mapper::toResponse)
        );
    }

    @GetMapping("/{id}")
    public TodoResponse getById(@PathVariable Long id) {
        return mapper.toResponse(service.getById(id));
    }

    @PostMapping
    public ResponseEntity<TodoResponse> create(
            @RequestBody @Valid CreateTodoRequest request,
            UriComponentsBuilder uri
    ) {
        TodoResponse response = mapper.toResponse(
                service.create(request.title(), request.categoryId())
        );

        URI location = uri
                .path("/api/v1/todos/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @PutMapping("/{id}")
    public TodoResponse update(
            @PathVariable Long id,
            @RequestBody @Valid UpdateTodoRequest request
    ) {
        return mapper.toResponse(
                service.update(id, request.title(), request.completed())
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
