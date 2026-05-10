package com.fgz.taskmanager.ui;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.wm.ToolWindow;
import com.intellij.openapi.wm.ToolWindowFactory;
import com.intellij.ui.content.Content;
import com.intellij.ui.content.ContentFactory;
import org.jetbrains.annotations.NotNull;

public class TaskManagerToolWindowFactory implements ToolWindowFactory {
    private TaskPanel taskPanel;

    @Override
    public void createToolWindowContent(@NotNull Project project, @NotNull ToolWindow toolWindow) {
        taskPanel = new TaskPanel();
        ContentFactory contentFactory = ContentFactory.getInstance();
        Content content = contentFactory.createContent(taskPanel, "", false);
        toolWindow.getContentManager().addContent(content);
    }

    public TaskPanel getTaskPanel() {
        return taskPanel;
    }
}