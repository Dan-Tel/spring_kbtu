package com.example.demo.todo.domain;

import java.util.Objects;

public class Todo {
    private final Long id;
    private String title;
    private boolean completed;
    private final CategoryInfo category;

    private Todo(Long id, String title, boolean completed, CategoryInfo category) {
        this.id = id;
        this.title = validateTitle(title);
        this.completed = completed;
        this.category = category;
    }

    public static Todo create(String title, CategoryInfo category) {
        return new Todo(null, title, false, category);
    }

    public static Todo restore(Long id, String title, boolean completed, CategoryInfo category) {
        return new Todo(Objects.requireNonNull(id), title, completed, category);
    }

    public void update(String title, boolean completed) {
        this.title = validateTitle(title);
        this.completed = completed;
    }

    private static String validateTitle(String title) {
        if (title == null || title.isBlank() || title.length() > 64) {
            throw new IllegalArgumentException("Title must contain 1 to 64 characters");
        }
        return title;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public boolean isCompleted() { return completed; }
    public CategoryInfo getCategory() { return category; }
}
