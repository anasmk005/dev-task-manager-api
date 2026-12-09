package com.anass.taskmanager;

public record Task(long id, String title, String description, String status,
                   String priority, String dueDate) {
    public Task withId(long newId) {
        return new Task(newId, title, description, status, priority, dueDate);
    }
}
