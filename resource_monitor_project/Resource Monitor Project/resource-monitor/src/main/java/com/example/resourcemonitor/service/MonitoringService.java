package com.example.resourcemonitor.service;

import com.example.resourcemonitor.model.AlertEvent;
import com.example.resourcemonitor.model.DiskInfo;
import com.example.resourcemonitor.model.DiskSetting;
import com.example.resourcemonitor.model.MemoryInfo;
import com.example.resourcemonitor.model.MonitoringSettings;
import com.example.resourcemonitor.model.ThresholdType;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class MonitoringService {

    private final DiskMonitorService diskMonitorService;
    private final MemoryMonitorService memoryMonitorService;
    private final LogService logService;
    private final NotificationService notificationService;

    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    public MonitoringService() {
        this.diskMonitorService = new DiskMonitorService();
        this.memoryMonitorService = new MemoryMonitorService();
        this.logService = new LogService();
        this.notificationService = new NotificationService();
    }

    public void checkResources(MonitoringSettings settings) {
        List<String> alerts = new ArrayList<>();
        StringBuilder logText = new StringBuilder();

        String time = LocalDateTime.now().format(TIME_FORMATTER);

        logText.append(System.lineSeparator());
        logText.append("==================================================").append(System.lineSeparator());
        logText.append("[").append(time).append("] ПРОВЕРКА РЕСУРСОВ").append(System.lineSeparator());
        logText.append(System.lineSeparator());

        appendDiskSection(settings, logText, alerts);
        logText.append(System.lineSeparator());
        appendMemorySection(settings, logText, alerts);
        logText.append(System.lineSeparator());
        appendAlertsSection(logText, alerts);
        logText.append("==================================================");

        String finalLogText = logText.toString();

        System.out.println(finalLogText);
        logService.log(finalLogText);
    }

    private void appendDiskSection(MonitoringSettings settings, StringBuilder logText, List<String> alerts) {
        List<DiskInfo> disks = diskMonitorService.getAllDisks();

        logText.append("Диски:").append(System.lineSeparator());

        for (DiskInfo disk : disks) {
            DiskSetting diskSetting = findDiskSetting(settings, disk.getDiskName());

            if (diskSetting == null) {
                continue;
            }

            boolean exceeded = isDiskThresholdExceeded(disk, diskSetting);

            logText.append(String.format(
                    "  %-8s %6.1f%% (free: %7.1f GB)%s",
                    "Disk " + clearDiskName(disk.getDiskName()),
                    disk.getUsedPercent(),
                    disk.getFreeSpaceGb(),
                    exceeded ? "  [LIMIT]" : ""
            )).append(System.lineSeparator());

            if (exceeded) {
                String alertMessage = "Превышен порог диска: " + disk.getDiskName();
                alerts.add("Диск " + clearDiskName(disk.getDiskName()) + ": превышен порог");

                AlertEvent event = new AlertEvent(
                        "Disk",
                        disk.getDiskName(),
                        alertMessage,
                        LocalDateTime.now()
                );

                notificationService.notify(event);
            }
        }
    }

    private void appendMemorySection(MonitoringSettings settings, StringBuilder logText, List<String> alerts) {
        MemoryInfo memoryInfo = memoryMonitorService.getMemoryInfo();

        boolean exceeded = isMemoryThresholdExceeded(memoryInfo, settings);

        logText.append("Память:").append(System.lineSeparator());
        logText.append(String.format(
                "  %-8s %6.1f%% (free: %7.1f GB)%s",
                "RAM",
                memoryInfo.getUsedPercent(),
                memoryInfo.getFreeMemoryGb(),
                exceeded ? "  [LIMIT]" : ""
        )).append(System.lineSeparator());

        if (exceeded) {
            String alertMessage = "Превышен порог памяти";
            alerts.add("Память: превышен порог");

            AlertEvent event = new AlertEvent(
                    "Память",
                    "RAM",
                    alertMessage,
                    LocalDateTime.now()
            );

            notificationService.notify(event);
        }
    }

    private void appendAlertsSection(StringBuilder logText, List<String> alerts) {
        logText.append("Оповещения:").append(System.lineSeparator());

        if (alerts.isEmpty()) {
            logText.append("  Нет превышений").append(System.lineSeparator());
            return;
        }

        for (String alert : alerts) {
            logText.append("  - ").append(alert).append(System.lineSeparator());
        }
    }

    private DiskSetting findDiskSetting(MonitoringSettings settings, String diskName) {
        for (DiskSetting diskSetting : settings.getDiskSettings()) {
            if (diskSetting.getDiskName().equals(diskName)) {
                return diskSetting;
            }
        }
        return null;
    }

    private String clearDiskName(String diskName) {
        return diskName.replace("\\", "");
    }

    private boolean isDiskThresholdExceeded(DiskInfo disk, DiskSetting diskSetting) {
        if (diskSetting.getThresholdType() == ThresholdType.ABSOLUTE_GB) {
            return disk.getFreeSpaceGb() <= diskSetting.getThresholdValue();
        }

        return disk.getUsedPercent() >= diskSetting.getThresholdValue();
    }

    private boolean isMemoryThresholdExceeded(MemoryInfo memoryInfo, MonitoringSettings settings) {
        if (settings.getMemoryThresholdType() == ThresholdType.ABSOLUTE_GB) {
            return memoryInfo.getFreeMemoryGb() <= settings.getMemoryThresholdValue();
        }

        return memoryInfo.getUsedPercent() >= settings.getMemoryThresholdValue();
    }
}
