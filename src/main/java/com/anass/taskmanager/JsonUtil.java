package com.anass.taskmanager;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class JsonUtil {
    private JsonUtil() {}

    static String escape(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    static String field(String json, String name) {
        Pattern pattern = Pattern.compile(
                "\"" + Pattern.quote(name) + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");
        Matcher matcher = pattern.matcher(json == null ? "" : json);
        if (!matcher.find()) return "";
        return matcher.group(1)
                .replace("\\\"", "\"")
                .replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\t", "\t")
                .replace("\\\\", "\\");
    }

    static String taskToJson(Task task) {
        return "{"
                + "\"id\":" + task.id() + ","
                + "\"title\":\"" + escape(task.title()) + "\","
                + "\"description\":\"" + escape(task.description()) + "\","
                + "\"status\":\"" + escape(task.status()) + "\","
                + "\"priority\":\"" + escape(task.priority()) + "\","
                + "\"dueDate\":\"" + escape(task.dueDate()) + "\""
                + "}";
    }

    static Task taskFromJson(String json) {
        String title = field(json, "title").trim();
        if (title.isBlank()) {
            throw new IllegalArgumentException("Le champ title est obligatoire");
        }
        String status = field(json, "status").trim();
        String priority = field(json, "priority").trim();
        return new Task(0, title, field(json, "description").trim(),
                status.isBlank() ? "TODO" : status,
                priority.isBlank() ? "MEDIUM" : priority,
                field(json, "dueDate").trim());
    }
}
