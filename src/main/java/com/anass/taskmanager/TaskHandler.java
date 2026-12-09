package com.anass.taskmanager;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

public final class TaskHandler implements HttpHandler {
    private final TaskStore store;

    public TaskHandler(TaskStore store) {
        this.store = store;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();
            if ("/health".equals(path) && "GET".equals(method)) {
                send(exchange, 200, "{\"status\":\"ok\"}");
            } else if ("/tasks".equals(path) && "GET".equals(method)) {
                String body = store.findAll().stream()
                        .map(JsonUtil::taskToJson)
                        .collect(Collectors.joining(",", "[", "]"));
                send(exchange, 200, body);
            } else if ("/tasks".equals(path) && "POST".equals(method)) {
                Task created = store.create(JsonUtil.taskFromJson(readBody(exchange)));
                send(exchange, 201, JsonUtil.taskToJson(created));
            } else if (path.startsWith("/tasks/")) {
                handleOne(exchange, method, parseId(path));
            } else {
                send(exchange, 404, error("Route introuvable"));
            }
        } catch (IllegalArgumentException e) {
            send(exchange, 400, error(e.getMessage()));
        } catch (Exception e) {
            send(exchange, 500, error("Erreur interne"));
        }
    }

    private void handleOne(HttpExchange exchange, String method, long id) throws IOException {
        switch (method) {
            case "GET" -> store.findById(id)
                    .ifPresentOrElse(
                            task -> sendQuietly(exchange, 200, JsonUtil.taskToJson(task)),
                            () -> sendQuietly(exchange, 404, error("Tâche introuvable")));
            case "PUT" -> {
                Task input = JsonUtil.taskFromJson(readBody(exchange));
                store.update(id, input)
                        .ifPresentOrElse(
                                task -> sendQuietly(exchange, 200, JsonUtil.taskToJson(task)),
                                () -> sendQuietly(exchange, 404, error("Tâche introuvable")));
            }
            case "DELETE" -> {
                if (store.delete(id)) {
                    exchange.sendResponseHeaders(204, -1);
                    exchange.close();
                } else {
                    send(exchange, 404, error("Tâche introuvable"));
                }
            }
            default -> send(exchange, 405, error("Méthode non autorisée"));
        }
    }

    private long parseId(String path) {
        try {
            return Long.parseLong(path.substring("/tasks/".length()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Identifiant invalide");
        }
    }

    private String readBody(HttpExchange exchange) throws IOException {
        return new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }

    private String error(String message) {
        return "{\"error\":\"" + JsonUtil.escape(message) + "\"}";
    }

    private void sendQuietly(HttpExchange exchange, int status, String body) {
        try {
            send(exchange, status, body);
        } catch (IOException ignored) {
            exchange.close();
        }
    }

    private void send(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }
}
