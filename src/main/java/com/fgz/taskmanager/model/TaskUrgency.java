package com.fgz.taskmanager.model;

public enum TaskUrgency {
    URGENT("紧急", "urgent"),
    NORMAL("一般", "normal"),
    NOT_URGENT("不紧急", "not_urgent");

    private final String displayName;
    private final String value;

    TaskUrgency(String displayName, String value) {
        this.displayName = displayName;
        this.value = value;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getValue() {
        return value;
    }

    public static TaskUrgency fromValue(String value) {
        for (TaskUrgency urgency : values()) {
            if (urgency.value.equals(value)) {
                return urgency;
            }
        }
        return NORMAL;
    }

    public static TaskUrgency fromDisplayName(String displayName) {
        for (TaskUrgency urgency : values()) {
            if (urgency.displayName.equals(displayName)) {
                return urgency;
            }
        }
        return NORMAL;
    }
}