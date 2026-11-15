package com.example.demo.todo.web;

import com.example.demo.todo.app.TodoDetails;
import com.example.demo.todo.app.TodoService;
import com.example.demo.todo.domain.Todo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TodoController.class)
@Import(TodoApiMapper.class)
class TodoControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TodoService service;

    @Test
    void getTodo() throws Exception {
        Todo todo = Todo.restore(
                1L, "Learn Spring", false, null
        );

        when(service.getById(1L)).thenReturn(TodoDetails.from(todo));

        mockMvc.perform(get("/api/v1/todos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Learn Spring"))
                .andExpect(jsonPath("$.completed").value(false));
    }

    @Test
    void createTodo() throws Exception {
        Todo todo = Todo.restore(
                2L, "New Todo", false, null
        );

        when(service.create("New Todo", null)).thenReturn(todo);

        mockMvc.perform(post("/api/v1/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "New Todo",
                                    "categoryId": null
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.title").value("New Todo"));
    }
}
