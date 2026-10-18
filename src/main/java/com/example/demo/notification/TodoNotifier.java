package com.example.demo.notification;

import com.example.demo.todo.domain.Todo;

public interface TodoNotifier {
    void onCreated(Todo todo);
}