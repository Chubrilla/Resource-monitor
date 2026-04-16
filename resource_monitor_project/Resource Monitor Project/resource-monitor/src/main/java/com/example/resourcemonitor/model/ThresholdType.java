package com.example.resourcemonitor.model;

public enum ThresholdType {
    PERCENT("Процент (%)"),
    ABSOLUTE_GB("Свободное место (ГБ)");

    private final String displayName;

    ThresholdType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}