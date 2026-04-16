package com.example.resourcemonitor.controller;

import com.example.resourcemonitor.model.DiskInfo;
import com.example.resourcemonitor.model.DiskSetting;
import com.example.resourcemonitor.model.MonitoringSettings;
import com.example.resourcemonitor.model.ThresholdType;
import com.example.resourcemonitor.service.DiskMonitorService;
import com.example.resourcemonitor.service.MonitoringService;
import com.example.resourcemonitor.service.SchedulerService;
import com.example.resourcemonitor.service.SessionService;
import com.example.resourcemonitor.service.SettingsService;
import com.example.resourcemonitor.service.TrayService;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import com.example.resourcemonitor.MainApp;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SettingsController {

    @FXML
    private TextField intervalField;

    @FXML
    private ComboBox<ThresholdType> memoryThresholdTypeBox;

    @FXML
    private TextField memoryThresholdValueField;

    @FXML
    private VBox disksContainer;

    @FXML
    private Label messageLabel;

    private final SettingsService settingsService = new SettingsService();
    private final MonitoringService monitoringService = new MonitoringService();
    private final SchedulerService schedulerService = new SchedulerService();
    private final TrayService trayService = new TrayService();
    private final DiskMonitorService diskMonitorService = new DiskMonitorService();
    private final SessionService sessionService = new SessionService();

    private final Map<String, ComboBox<ThresholdType>> diskThresholdTypeBoxes = new HashMap<>();
    private final Map<String, TextField> diskThresholdValueFields = new HashMap<>();

    @FXML
    public void initialize() {
        setupMemoryThresholdControls();
        createDiskFields();
        loadSavedSettings();
    }

    private void setupMemoryThresholdControls() {
        memoryThresholdTypeBox.getItems().addAll(ThresholdType.values());
        memoryThresholdTypeBox.setValue(ThresholdType.PERCENT);
        updateThresholdPrompt(memoryThresholdTypeBox, memoryThresholdValueField);
        memoryThresholdTypeBox.setOnAction(event ->
                updateThresholdPrompt(memoryThresholdTypeBox, memoryThresholdValueField)
        );
    }

    private void createDiskFields() {
        List<DiskInfo> disks = diskMonitorService.getAllDisks();

        for (DiskInfo disk : disks) {
            Label diskLabel = new Label("Диск " + disk.getDiskName());

            Label typeLabel = new Label("Тип порога");
            ComboBox<ThresholdType> thresholdTypeBox = new ComboBox<>();
            thresholdTypeBox.getItems().addAll(ThresholdType.values());
            thresholdTypeBox.setValue(ThresholdType.PERCENT);

            Label valueLabel = new Label("Значение порога");
            TextField thresholdValueField = new TextField();
            updateThresholdPrompt(thresholdTypeBox, thresholdValueField);

            thresholdTypeBox.setOnAction(event ->
                    updateThresholdPrompt(thresholdTypeBox, thresholdValueField)
            );

            VBox diskBox = new VBox(6);
            diskBox.getChildren().addAll(
                    diskLabel,
                    typeLabel,
                    thresholdTypeBox,
                    valueLabel,
                    thresholdValueField
            );

            disksContainer.getChildren().add(diskBox);

            diskThresholdTypeBoxes.put(disk.getDiskName(), thresholdTypeBox);
            diskThresholdValueFields.put(disk.getDiskName(), thresholdValueField);
        }
    }

    @FXML
    private void handleSaveAndStart() {
        try {
            MonitoringSettings settings = readSettingsFromFields();
            settingsService.saveSettings(settings);
            schedulerService.startMonitoring(settings);

            Stage stage = (Stage) messageLabel.getScene().getWindow();
            trayService.initTray();
            stage.hide();

        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Ошибка запуска программы");
        }
    }

    @FXML
    private void handleCheckNow() {
        try {
            MonitoringSettings settings = readSettingsFromFields();
            monitoringService.checkResources(settings);
            messageLabel.setText("Проверка выполнена, смотри консоль и лог");
        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Ошибка проверки");
        }
    }

    @FXML
    private void handleLogout() {
        try {
            sessionService.clearSession();
            schedulerService.stopMonitoring();

            Stage stage = (Stage) messageLabel.getScene().getWindow();
            stage.hide();

            MainApp.openLoginWindow();

        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Ошибка выхода из профиля");
        }
    }

    private MonitoringSettings readSettingsFromFields() {
        MonitoringSettings settings = new MonitoringSettings();

        int interval = Integer.parseInt(intervalField.getText());
        if (interval <= 0) {
            throw new IllegalArgumentException("Интервал должен быть больше 0");
        }

        settings.setCheckIntervalSeconds(interval);
        settings.setMemoryThresholdType(memoryThresholdTypeBox.getValue());
        settings.setMemoryThresholdValue(Double.parseDouble(memoryThresholdValueField.getText()));

        List<DiskSetting> diskSettings = new ArrayList<>();

        for (String diskName : diskThresholdValueFields.keySet()) {
            ThresholdType thresholdType = diskThresholdTypeBoxes.get(diskName).getValue();
            double thresholdValue = Double.parseDouble(diskThresholdValueFields.get(diskName).getText());

            diskSettings.add(new DiskSetting(diskName, thresholdType, thresholdValue));
        }

        settings.setDiskSettings(diskSettings);
        return settings;
    }

    private void loadSavedSettings() {
        try {
            MonitoringSettings settings = settingsService.loadSettings();

            intervalField.setText(String.valueOf(settings.getCheckIntervalSeconds()));
            memoryThresholdTypeBox.setValue(settings.getMemoryThresholdType());
            memoryThresholdValueField.setText(String.valueOf(settings.getMemoryThresholdValue()));
            updateThresholdPrompt(memoryThresholdTypeBox, memoryThresholdValueField);

            for (DiskSetting diskSetting : settings.getDiskSettings()) {
                ComboBox<ThresholdType> thresholdTypeBox = diskThresholdTypeBoxes.get(diskSetting.getDiskName());
                TextField thresholdValueField = diskThresholdValueFields.get(diskSetting.getDiskName());

                if (thresholdTypeBox != null && thresholdValueField != null) {
                    thresholdTypeBox.setValue(diskSetting.getThresholdType());
                    thresholdValueField.setText(String.valueOf(diskSetting.getThresholdValue()));
                    updateThresholdPrompt(thresholdTypeBox, thresholdValueField);
                }
            }
        } catch (Exception e) {
            intervalField.setText("60");
            memoryThresholdTypeBox.setValue(ThresholdType.PERCENT);
            memoryThresholdValueField.setText("85");
            updateThresholdPrompt(memoryThresholdTypeBox, memoryThresholdValueField);

            for (String diskName : diskThresholdValueFields.keySet()) {
                diskThresholdTypeBoxes.get(diskName).setValue(ThresholdType.PERCENT);
                diskThresholdValueFields.get(diskName).setText("80");
                updateThresholdPrompt(
                        diskThresholdTypeBoxes.get(diskName),
                        diskThresholdValueFields.get(diskName)
                );
            }
        }
    }

    private void updateThresholdPrompt(ComboBox<ThresholdType> thresholdTypeBox, TextField thresholdValueField) {
        ThresholdType thresholdType = thresholdTypeBox.getValue();

        if (thresholdType == ThresholdType.ABSOLUTE_GB) {
            thresholdValueField.setPromptText("Например: 10");
            return;
        }

        thresholdValueField.setPromptText("Например: 80");
    }
}
