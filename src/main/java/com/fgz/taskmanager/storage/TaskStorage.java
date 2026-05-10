package com.fgz.taskmanager.storage;

import com.fgz.taskmanager.model.Task;
import com.fgz.taskmanager.model.TaskPriority;
import com.fgz.taskmanager.model.TaskUrgency;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.util.io.FileUtil;
import com.intellij.openapi.util.text.StringUtil;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class TaskStorage {
    private static final String STORAGE_DIR_NAME = "fgz-task-manager";
    private static final String STORAGE_FILE_NAME = "tasks.json";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;
    private final File storageFile;

    private List<Task> tasks = new ArrayList<>();

    public TaskStorage() {
        this.storageFile = getStorageFile();
        loadTasks();
    }

    private File getStorageFile() {
        String homeDir = System.getProperty("user.home");
        File configDir = new File(homeDir, ".fgz-task-manager");
        if (!configDir.exists()) {
            configDir.mkdirs();
        }
        return new File(configDir, STORAGE_FILE_NAME);
    }

    private void loadTasks() {
        if (!storageFile.exists()) {
            tasks = new ArrayList<>();
            return;
        }
        try {
            String content = FileUtil.loadFile(storageFile);
            tasks = parseJson(content);
        } catch (IOException e) {
            tasks = new ArrayList<>();
        }
    }

    private void saveTasks() {
        try {
            String content = toJson(tasks);
            FileUtil.writeToFile(storageFile, content);
        } catch (IOException e) {
        }
    }

    private List<Task> parseJson(String json) {
        List<Task> result = new ArrayList<>();
        if (json == null || json.trim().isEmpty()) {
            return result;
        }

        String content = json.trim();
        if (!content.startsWith("[") || !content.endsWith("]")) {
            return result;
        }

        content = content.substring(1, content.length() - 1);
        List<String> taskStrings = splitJsonObjects(content);

        for (String taskStr : taskStrings) {
            try {
                Task task = parseTask(taskStr);
                if (task != null) {
                    result.add(task);
                }
            } catch (Exception e) {
            }
        }

        return result;
    }

    private List<String> splitJsonObjects(String content) {
        List<String> result = new ArrayList<>();
        int depth = 0;
        int start = 0;

        for (int i = 0; i < content.length(); i++) {
            char c = content.charAt(i);
            if (c == '{') {
                depth++;
                if (depth == 1) {
                    start = i;
                }
            } else if (c == '}') {
                depth--;
                if (depth == 0) {
                    result.add(content.substring(start, i + 1));
                }
            } else if (c == '"') {
                i = skipString(content, i);
            }
        }

        return result;
    }

    private int skipString(String content, int start) {
        for (int i = start + 1; i < content.length(); i++) {
            if (content.charAt(i) == '"' && content.charAt(i - 1) != '\\') {
                return i;
            }
        }
        return content.length();
    }

    private Task parseTask(String json) {
        Task task = new Task();

        task.setId(getFieldValue(json, "id"));
        task.setName(getFieldValue(json, "name"));
        task.setDescription(getFieldValue(json, "description"));

        String priorityStr = getFieldValue(json, "priority");
        if (priorityStr != null) {
            task.setPriority(TaskPriority.fromValue(priorityStr));
        }

        String urgencyStr = getFieldValue(json, "urgency");
        if (urgencyStr != null) {
            task.setUrgency(TaskUrgency.fromValue(urgencyStr));
        }

        String deadlineStr = getFieldValue(json, "deadline");
        if (deadlineStr != null && !deadlineStr.isEmpty()) {
            try {
                task.setDeadline(LocalDate.parse(deadlineStr, DATE_FORMATTER));
            } catch (Exception e) {
            }
        }

        String completedStr = getFieldValue(json, "completed");
        if (completedStr != null) {
            task.setCompleted(Boolean.parseBoolean(completedStr));
        }

        return task;
    }

    private String getFieldValue(String json, String fieldName) {
        String pattern = "\"" + fieldName + "\":\"";
        int start = json.indexOf(pattern);
        if (start == -1) {
            pattern = "\"" + fieldName + "\": ";
            start = json.indexOf(pattern);
            if (start == -1) {
                return null;
            }
            start += pattern.length();
            int end = json.indexOf(",", start);
            if (end == -1) {
                end = json.indexOf("}", start);
            }
            return json.substring(start, end).trim();
        }

        start += pattern.length();
        int end = start;
        while (end < json.length()) {
            char c = json.charAt(end);
            if (c == '"' && json.charAt(end - 1) != '\\') {
                break;
            }
            end++;
        }

        return json.substring(start, end);
    }

    private String toJson(List<Task> tasks) {
        if (tasks.isEmpty()) {
            return "[]";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("[\n");

        for (int i = 0; i < tasks.size(); i++) {
            if (i > 0) {
                sb.append(",\n");
            }
            sb.append(toJson(tasks.get(i)));
        }

        sb.append("\n]");
        return sb.toString();
    }

    private String toJson(Task task) {
        StringBuilder sb = new StringBuilder();
        sb.append("  {\n");
        sb.append("    \"id\": \"").append(escapeJson(task.getId())).append("\",\n");
        sb.append("    \"name\": \"").append(escapeJson(task.getName())).append("\",\n");
        sb.append("    \"description\": \"").append(escapeJson(task.getDescription())).append("\",\n");
        sb.append("    \"priority\": \"").append(task.getPriority().getValue()).append("\",\n");
        sb.append("    \"urgency\": \"").append(task.getUrgency().getValue()).append("\",\n");
        sb.append("    \"deadline\": ");
        if (task.getDeadline() != null) {
            sb.append("\"").append(task.getDeadline().format(DATE_FORMATTER)).append("\"");
        } else {
            sb.append("null");
        }
        sb.append(",\n");
        sb.append("    \"completed\": ").append(task.isCompleted());
        sb.append("\n  }");
        return sb.toString();
    }

    private String escapeJson(String str) {
        if (str == null) {
            return "";
        }
        return str.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    public synchronized List<Task> getAllTasks() {
        return new ArrayList<>(tasks);
    }

    public synchronized void addTask(Task task) {
        tasks.add(task);
        saveTasks();
    }

    public synchronized void updateTask(Task task) {
        int index = tasks.indexOf(task);
        if (index != -1) {
            tasks.set(index, task);
            saveTasks();
        }
    }

    public synchronized void deleteTask(String taskId) {
        tasks = tasks.stream().filter(t -> !t.getId().equals(taskId)).collect(Collectors.toList());
        saveTasks();
    }

    public synchronized void deleteTasks(List<String> taskIds) {
        tasks = tasks.stream().filter(t -> !taskIds.contains(t.getId())).collect(Collectors.toList());
        saveTasks();
    }

    public synchronized void clearAllTasks() {
        tasks.clear();
        saveTasks();
    }

    public synchronized int getTaskCount() {
        return tasks.size();
    }

    public synchronized void exportToFile(@NotNull File exportFile) throws IOException {
        String content = toJson(tasks);
        FileUtil.writeToFile(exportFile, content);
    }

    public synchronized void importFromFile(@NotNull File importFile) throws IOException {
        String content = FileUtil.loadFile(importFile);
        tasks = parseJson(content);
        saveTasks();
    }
}