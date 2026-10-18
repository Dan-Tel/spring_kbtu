package com.example.demo.notification;

import com.example.demo.todo.domain.Todo;

import org.springframework.stereotype.Component;

@Component
public class ConsoleTodoNotifier implements TodoNotifier {
    @Override
    public void onCreated(Todo todo) {
        System.out.println("[Console] Todo created: " + todo.getTitle() + " (id=" + todo.getId() + ")");
    }
}