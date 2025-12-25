package com.example.model.enums;

public enum MilestoneStatus {
    OPEN("open"),
    ACTIVE("active"),
    CLOSED("closed");

    private final String value;

    MilestoneStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
