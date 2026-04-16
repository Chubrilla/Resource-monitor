package com.example.resourcemonitor.service;

import com.example.resourcemonitor.model.DiskSetting;
import com.example.resourcemonitor.model.MonitoringSettings;
import com.example.resourcemonitor.model.ThresholdType;
import com.example.resourcemonitor.util.FilePathUtil;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Properties;

public class SettingsService {

    public void saveSettings(MonitoringSettings settings) throws IOException {
        Properties properties = new Properties();

        properties.setProperty("memory.threshold.type", settings.getMemoryThresholdType().name());
        properties.setProperty("memory.threshold.value", String.valueOf(settings.getMemoryThresholdValue()));
        properties.setProperty("check.interval.seconds", String.valueOf(settings.getCheckIntervalSeconds()));

        for (DiskSetting diskSetting : settings.getDiskSettings()) {
            String diskKey = diskSetting.getDiskName().replace("\\", "_").replace(":", "_");

            properties.setProperty("disk." + diskKey + ".name", diskSetting.getDiskName());
            properties.setProperty("disk." + diskKey + ".threshold.type", diskSetting.getThresholdType().name());
            properties.setProperty("disk." + diskKey + ".threshold.value", String.valueOf(diskSetting.getThresholdValue()));
        }

        try (FileOutputStream outputStream = new FileOutputStream(FilePathUtil.getSettingsFilePath())) {
            properties.store(outputStream, "Monitoring settings");
        }
    }

    public MonitoringSettings loadSettings() throws IOException {
        Properties properties = new Properties();
        MonitoringSettings settings = new MonitoringSettings();

        try (FileInputStream inputStream = new FileInputStream(FilePathUtil.getSettingsFilePath())) {
            properties.load(inputStream);

            ThresholdType memoryThresholdType = parseThresholdType(
                    properties.getProperty("memory.threshold.type", "PERCENT")
            );
            settings.setMemoryThresholdType(memoryThresholdType);
            settings.setMemoryThresholdValue(readMemoryThresholdValue(properties, memoryThresholdType));
            settings.setCheckIntervalSeconds(
                    Integer.parseInt(properties.getProperty("check.interval.seconds", "60"))
            );

            ArrayList<DiskSetting> diskSettings = new ArrayList<>();

            for (String key : properties.stringPropertyNames()) {
                if (key.startsWith("disk.") && key.endsWith(".name")) {
                    String prefix = key.substring(0, key.length() - 5);

                    String diskName = properties.getProperty(prefix + ".name");
                    ThresholdType thresholdType = parseThresholdType(
                            properties.getProperty(prefix + ".threshold.type", "PERCENT")
                    );
                    double thresholdValue = readDiskThresholdValue(properties, prefix, thresholdType);

                    diskSettings.add(new DiskSetting(diskName, thresholdType, thresholdValue));
                }
            }

            settings.setDiskSettings(diskSettings);
        }

        return settings;
    }

    private ThresholdType parseThresholdType(String rawValue) {
        try {
            return ThresholdType.valueOf(rawValue);
        } catch (IllegalArgumentException e) {
            return ThresholdType.PERCENT;
        }
    }

    private double readMemoryThresholdValue(Properties properties, ThresholdType thresholdType) {
        String newValue = properties.getProperty("memory.threshold.value");
        if (newValue != null) {
            return Double.parseDouble(newValue);
        }

        if (thresholdType == ThresholdType.ABSOLUTE_GB) {
            return Double.parseDouble(properties.getProperty("memory.absolute.limit", "2"));
        }

        return Double.parseDouble(properties.getProperty("memory.percent.limit", "85"));
    }

    private double readDiskThresholdValue(Properties properties, String prefix, ThresholdType thresholdType) {
        String newValue = properties.getProperty(prefix + ".threshold.value");
        if (newValue != null) {
            return Double.parseDouble(newValue);
        }

        if (thresholdType == ThresholdType.ABSOLUTE_GB) {
            return Double.parseDouble(properties.getProperty(prefix + ".absolute", "10"));
        }

        return Double.parseDouble(properties.getProperty(prefix + ".percent", "80"));
    }
}