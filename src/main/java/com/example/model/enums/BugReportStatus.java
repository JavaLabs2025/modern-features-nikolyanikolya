package com.example.model.enums;

public enum BugReportStatus {

    OPEN("open"),
    CLOSED("closed"),
    TESTED("tested"),
    FIXED("fixed");

    private final String value;

    BugReportStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
