package com.anass.taskmanager;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public final class TaskStore {
    private final Map<Long, Task> tasks = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public Task create(Task task) {
        Task saved = task.withId(nextId.getAndIncrement());
        tasks.put(saved.id(), saved);
        return saved;
    }

    public List<Task> findAll() {
        List<Task> result = new ArrayList<>(tasks.values());
        result.sort((a, b) -> Long.compare(a.id(), b.id()));
        return result;
    }

    public Optional<Task> findById(long id) {
        return Optional.ofNullable(tasks.get(id));
    }

    public Optional<Task> update(long id, Task task) {
        if (!tasks.containsKey(id)) {
            return Optional.empty();
        }
        Task saved = task.withId(id);
        tasks.put(id, saved);
        return Optional.of(saved);
    }

    public boolean delete(long id) {
        return tasks.remove(id) != null;
    }
}
