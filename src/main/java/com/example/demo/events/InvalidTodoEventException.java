package com.example.demo.events;

public class InvalidTodoEventException extends RuntimeException {
    public InvalidTodoEventException(String message) {
        super(message);
    }
}