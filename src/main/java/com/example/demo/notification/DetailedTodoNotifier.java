package com.example.demo.notification;

import com.example.demo.todo.domain.Todo;

import org.springframework.stereotype.Component;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

@Component
@ConditionalOnProperty(
        prefix = "todo.notifications.detailed",
        name = "enabled",
        havingValue = "true"
)
public class DetailedTodoNotifier implements TodoNotifier {
    @Override
    public void onCreated(Todo todo) {
        System.out.println("[Detailed] Todo #" + todo.getId() + " created; title=" + todo.getTitle() + "; completed=" + todo.isCompleted());
    }
}