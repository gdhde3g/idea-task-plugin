package com.fgz.taskmanager.storage;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.Service;

@Service
public final class TaskStorageService {
    private final TaskStorage storage;

    public TaskStorageService() {
        this.storage = new TaskStorage();
    }

    public static TaskStorageService getInstance() {
        return ApplicationManager.getApplication().getService(TaskStorageService.class);
    }

    public TaskStorage getStorage() {
        return storage;
    }
}