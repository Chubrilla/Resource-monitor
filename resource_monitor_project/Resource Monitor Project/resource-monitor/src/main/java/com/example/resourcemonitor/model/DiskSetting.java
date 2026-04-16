package com.example.resourcemonitor.model;

public class DiskSetting {

    private String diskName;
    private ThresholdType thresholdType;
    private double thresholdValue;

    public DiskSetting() {
    }

    public DiskSetting(String diskName, ThresholdType thresholdType, double thresholdValue) {
        this.diskName = diskName;
        this.thresholdType = thresholdType;
        this.thresholdValue = thresholdValue;
    }

    public String getDiskName() {
        return diskName;
    }

    public void setDiskName(String diskName) {
        this.diskName = diskName;
    }

    public ThresholdType getThresholdType() {
        return thresholdType;
    }

    public void setThresholdType(ThresholdType thresholdType) {
        this.thresholdType = thresholdType;
    }

    public double getThresholdValue() {
        return thresholdValue;
    }

    public void setThresholdValue(double thresholdValue) {
        this.thresholdValue = thresholdValue;
    }
}