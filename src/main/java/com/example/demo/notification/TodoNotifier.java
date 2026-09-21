package com.example.demo.notification;

import com.example.demo.Todo;

public interface TodoNotifier {
    void onCreated(Todo todo);
}