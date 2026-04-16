package com.example.resourcemonitor.model;

import java.util.ArrayList;
import java.util.List;

public class MonitoringSettings {

    private List<DiskSetting> diskSettings;
    private ThresholdType memoryThresholdType;
    private double memoryThresholdValue;
    private int checkIntervalSeconds;

    public MonitoringSettings() {
        this.diskSettings = new ArrayList<>();
        this.memoryThresholdType = ThresholdType.PERCENT;
    }

    public List<DiskSetting> getDiskSettings() {
        return diskSettings;
    }

    public void setDiskSettings(List<DiskSetting> diskSettings) {
        this.diskSettings = diskSettings;
    }

    public ThresholdType getMemoryThresholdType() {
        return memoryThresholdType;
    }

    public void setMemoryThresholdType(ThresholdType memoryThresholdType) {
        this.memoryThresholdType = memoryThresholdType;
    }

    public double getMemoryThresholdValue() {
        return memoryThresholdValue;
    }

    public void setMemoryThresholdValue(double memoryThresholdValue) {
        this.memoryThresholdValue = memoryThresholdValue;
    }

    public int getCheckIntervalSeconds() {
        return checkIntervalSeconds;
    }

    public void setCheckIntervalSeconds(int checkIntervalSeconds) {
        this.checkIntervalSeconds = checkIntervalSeconds;
    }
}