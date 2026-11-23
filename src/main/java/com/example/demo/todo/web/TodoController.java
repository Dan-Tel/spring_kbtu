package com.example.demo.todo.web;

import com.example.demo.todo.app.TodoService;
import com.example.demo.todo.web.dto.CreateTodoRequest;
import com.example.demo.todo.web.dto.TodoResponse;
import com.example.demo.todo.web.dto.UpdateTodoRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@Tag(name = "Todos", description = "Todo management")
@RestController
@RequestMapping("/api/v1/todos")
public class TodoController {

    private final TodoService service;
    private final TodoApiMapper mapper;

    public TodoController(TodoService service, TodoApiMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @Operation(summary = "List todos")
    @ApiResponse(
            responseCode = "200",
            description = "Paged list of todos"
    )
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

    @Operation(summary = "Get a todo by ID")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Todo found"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Todo not found",
                    content = @Content(
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    @GetMapping("/{id}")
    public TodoResponse getById(@PathVariable Long id) {
        return mapper.toResponse(service.getById(id));
    }

    @Operation(summary = "Create a todo")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Todo created"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Request validation failed",
                    content = @Content(
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Category not found",
                    content = @Content(
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    @SecurityRequirement(name = "bearerAuth")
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

    @Operation(summary = "Update a todo")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Todo updated"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Request validation failed",
                    content = @Content(
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Todo not found",
                    content = @Content(
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    public TodoResponse update(
            @PathVariable Long id,
            @RequestBody @Valid UpdateTodoRequest request
    ) {
        return mapper.toResponse(
                service.update(id, request.title(), request.completed())
        );
    }

    @Operation(summary = "Delete a todo")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Todo deleted",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Todo not found",
                    content = @Content(
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}