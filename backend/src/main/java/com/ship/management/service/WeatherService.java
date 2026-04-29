package com.ship.management.service;

import com.ship.management.entity.*;
import com.ship.management.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class WeatherService {

    @Autowired
    private WeatherDataRepository weatherDataRepository;

    @Autowired
    private WeatherAlertSettingRepository alertSettingRepository;

    @Autowired
    private WeatherAlertNotificationRepository alertNotificationRepository;

    @Autowired
    private ShipRepository shipRepository;

    @Autowired
    private UserRepository userRepository;

    public Page<WeatherData> findAllWeatherData(Pageable pageable) {
        return weatherDataRepository.findAll(pageable);
    }

    public List<WeatherData> findWeatherDataByShipId(Long shipId) {
        return weatherDataRepository.findByShipIdOrderByObservationTimeDesc(shipId);
    }

    public Page<WeatherData> findWeatherDataByShipId(Long shipId, Pageable pageable) {
        return weatherDataRepository.findByShipIdOrderByObservationTimeDesc(shipId, pageable);
    }

    public Optional<WeatherData> findWeatherDataById(Long id) {
        return weatherDataRepository.findById(id);
    }

    public List<WeatherData> findWeatherDataByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        return weatherDataRepository.findByObservationTimeBetweenOrderByObservationTimeDesc(startTime, endTime);
    }

    public List<WeatherData> findTyphoonData() {
        return weatherDataRepository.findByTyphoonNameIsNotNullOrderByObservationTimeDesc();
    }

    public List<WeatherData> findAlertLevelData(String alertLevel) {
        return weatherDataRepository.findByAlertLevelOrderByObservationTimeDesc(alertLevel);
    }

    @Transactional
    public WeatherData saveWeatherData(WeatherData weatherData, Long shipId) {
        if (shipId != null) {
            Ship ship = shipRepository.findById(shipId)
                    .orElseThrow(() -> new RuntimeException("船舶不存在"));
            weatherData.setShip(ship);
        }

        if (weatherData.getObservationTime() == null) {
            weatherData.setObservationTime(LocalDateTime.now());
        }

        determineAlertLevel(weatherData);

        WeatherData savedData = weatherDataRepository.save(weatherData);

        checkAndGenerateAlerts(savedData);

        return savedData;
    }

    private void determineAlertLevel(WeatherData weatherData) {
        List<WeatherAlertSetting> settings = alertSettingRepository.findByEnabledTrueOrderByCreatedAtDesc();
        if (settings.isEmpty()) {
            weatherData.setAlertLevel("NORMAL");
            return;
        }

        boolean hasCriticalAlert = false;
        boolean hasWarningAlert = false;

        for (WeatherAlertSetting setting : settings) {
            if (setting.getShip() != null && weatherData.getShip() != null &&
                !setting.getShip().getId().equals(weatherData.getShip().getId())) {
                continue;
            }

            if (setting.getWindSpeedThreshold() != null && weatherData.getWindSpeed() != null) {
                if (weatherData.getWindSpeed().compareTo(setting.getWindSpeedThreshold()) >= 0) {
                    if ("CRITICAL".equals(setting.getAlertLevel())) {
                        hasCriticalAlert = true;
                    } else {
                        hasWarningAlert = true;
                    }
                }
            }

            if (setting.getWaveHeightThreshold() != null && weatherData.getWaveHeight() != null) {
                if (weatherData.getWaveHeight().compareTo(setting.getWaveHeightThreshold()) >= 0) {
                    if ("CRITICAL".equals(setting.getAlertLevel())) {
                        hasCriticalAlert = true;
                    } else {
                        hasWarningAlert = true;
                    }
                }
            }

            if (setting.getVisibilityThreshold() != null && weatherData.getVisibility() != null) {
                if (weatherData.getVisibility().compareTo(setting.getVisibilityThreshold()) <= 0) {
                    if ("CRITICAL".equals(setting.getAlertLevel())) {
                        hasCriticalAlert = true;
                    } else {
                        hasWarningAlert = true;
                    }
                }
            }

            if (setting.getTyphoonRadiusThreshold() != null && weatherData.getTyphoonRadius() != null) {
                if (weatherData.getTyphoonRadius().compareTo(setting.getTyphoonRadiusThreshold()) <= 0) {
                    hasCriticalAlert = true;
                }
            }
        }

        if (hasCriticalAlert) {
            weatherData.setAlertLevel("CRITICAL");
        } else if (hasWarningAlert) {
            weatherData.setAlertLevel("WARNING");
        } else {
            weatherData.setAlertLevel("NORMAL");
        }
    }

    @Transactional
    public void checkAndGenerateAlerts(WeatherData weatherData) {
        if ("NORMAL".equals(weatherData.getAlertLevel())) {
            return;
        }

        List<WeatherAlertSetting> settings = alertSettingRepository.findByEnabledTrueOrderByCreatedAtDesc();
        
        for (WeatherAlertSetting setting : settings) {
            if (setting.getShip() != null && weatherData.getShip() != null &&
                !setting.getShip().getId().equals(weatherData.getShip().getId())) {
                continue;
            }

            boolean shouldAlert = false;
            List<String> alertTypes = new ArrayList<>();
            StringBuilder messageBuilder = new StringBuilder();
            StringBuilder suggestionBuilder = new StringBuilder();

            if (setting.getWindSpeedThreshold() != null && weatherData.getWindSpeed() != null &&
                weatherData.getWindSpeed().compareTo(setting.getWindSpeedThreshold()) >= 0) {
                shouldAlert = true;
                alertTypes.add("WIND");
                messageBuilder.append("风力: ").append(weatherData.getWindSpeed()).append("节, ");
                suggestionBuilder.append("建议调整航速或改变航线避航, ");
            }

            if (setting.getWaveHeightThreshold() != null && weatherData.getWaveHeight() != null &&
                weatherData.getWaveHeight().compareTo(setting.getWaveHeightThreshold()) >= 0) {
                shouldAlert = true;
                alertTypes.add("WAVE");
                messageBuilder.append("浪高: ").append(weatherData.getWaveHeight()).append("米, ");
                suggestionBuilder.append("建议避开大浪区域, ");
            }

            if (setting.getVisibilityThreshold() != null && weatherData.getVisibility() != null &&
                weatherData.getVisibility().compareTo(setting.getVisibilityThreshold()) <= 0) {
                shouldAlert = true;
                alertTypes.add("VISIBILITY");
                messageBuilder.append("能见度: ").append(weatherData.getVisibility()).append("海里, ");
                suggestionBuilder.append("建议减速航行并开启雷达, ");
            }

            if (setting.getTyphoonRadiusThreshold() != null && weatherData.getTyphoonRadius() != null &&
                weatherData.getTyphoonRadius().compareTo(setting.getTyphoonRadiusThreshold()) <= 0) {
                shouldAlert = true;
                alertTypes.add("TYPHOON");
                messageBuilder.append("台风").append(weatherData.getTyphoonName()).append("距离: ").append(weatherData.getTyphoonRadius()).append("海里, ");
                suggestionBuilder.append("强烈建议立即更改航线避开台风路径, ");
            }

            if (shouldAlert) {
                WeatherAlertNotification notification = new WeatherAlertNotification();
                notification.setAlertType(String.join(",", alertTypes));
                notification.setAlertLevel(weatherData.getAlertLevel());
                notification.setTitle(generateAlertTitle(alertTypes, weatherData.getAlertLevel()));
                notification.setMessage(messageBuilder.toString());
                notification.setSuggestion(suggestionBuilder.toString());
                notification.setAlertTime(LocalDateTime.now());
                notification.setWindSpeed(weatherData.getWindSpeed());
                notification.setWaveHeight(weatherData.getWaveHeight());
                notification.setVisibility(weatherData.getVisibility());
                notification.setTyphoonName(weatherData.getTyphoonName());
                notification.setTyphoonDistance(weatherData.getTyphoonRadius());
                notification.setLatitude(weatherData.getLatitude());
                notification.setLongitude(weatherData.getLongitude());
                notification.setNotifyStatus("PENDING");
                notification.setStatus("ACTIVE");
                notification.setShip(weatherData.getShip());
                notification.setWeatherData(weatherData);
                notification.setAlertSetting(setting);
                notification.setNotifyUsers(setting.getNotifyUsers());
                notification.setNotificationNumber("WAL-" + System.currentTimeMillis());

                alertNotificationRepository.save(notification);
            }
        }
    }

    private String generateAlertTitle(List<String> alertTypes, String alertLevel) {
        StringBuilder title = new StringBuilder();
        if ("CRITICAL".equals(alertLevel)) {
            title.append("【紧急预警】");
        } else {
            title.append("【气象预警】");
        }

        if (alertTypes.contains("TYPHOON")) {
            title.append("台风预警");
        } else if (alertTypes.contains("WIND")) {
            title.append("大风预警");
        } else if (alertTypes.contains("WAVE")) {
            title.append("大浪预警");
        } else if (alertTypes.contains("VISIBILITY")) {
            title.append("低能见度预警");
        }

        return title.toString();
    }

    public List<WeatherAlertSetting> findAllAlertSettings() {
        return alertSettingRepository.findAll();
    }

    public List<WeatherAlertSetting> findAlertSettingsByShipId(Long shipId) {
        return alertSettingRepository.findByShipIdOrderByCreatedAtDesc(shipId);
    }

    public Optional<WeatherAlertSetting> findAlertSettingById(Long id) {
        return alertSettingRepository.findById(id);
    }

    @Transactional
    public WeatherAlertSetting saveAlertSetting(WeatherAlertSetting setting, Long shipId) {
        if (shipId != null) {
            Ship ship = shipRepository.findById(shipId)
                    .orElseThrow(() -> new RuntimeException("船舶不存在"));
            setting.setShip(ship);
        }
        return alertSettingRepository.save(setting);
    }

    @Transactional
    public WeatherAlertSetting updateAlertSetting(Long id, WeatherAlertSetting settingDetails, Long shipId) {
        WeatherAlertSetting setting = alertSettingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("预警设置不存在"));

        setting.setSettingName(settingDetails.getSettingName());
        setting.setWindSpeedThreshold(settingDetails.getWindSpeedThreshold());
        setting.setWaveHeightThreshold(settingDetails.getWaveHeightThreshold());
        setting.setVisibilityThreshold(settingDetails.getVisibilityThreshold());
        setting.setTyphoonRadiusThreshold(settingDetails.getTyphoonRadiusThreshold());
        setting.setAirTempHighThreshold(settingDetails.getAirTempHighThreshold());
        setting.setAirTempLowThreshold(settingDetails.getAirTempLowThreshold());
        setting.setWaterTempThreshold(settingDetails.getWaterTempThreshold());
        setting.setAlertLevel(settingDetails.getAlertLevel());
        setting.setEnabled(settingDetails.getEnabled());
        setting.setNotifyUsers(settingDetails.getNotifyUsers());
        setting.setNotifyChannels(settingDetails.getNotifyChannels());
        setting.setDescription(settingDetails.getDescription());

        if (shipId != null) {
            Ship ship = shipRepository.findById(shipId)
                    .orElseThrow(() -> new RuntimeException("船舶不存在"));
            setting.setShip(ship);
        }

        return alertSettingRepository.save(setting);
    }

    @Transactional
    public void deleteAlertSetting(Long id) {
        alertSettingRepository.deleteById(id);
    }

    public Page<WeatherAlertNotification> findAllAlertNotifications(Pageable pageable) {
        return alertNotificationRepository.findAll(pageable);
    }

    public List<WeatherAlertNotification> findAlertNotificationsByShipId(Long shipId) {
        return alertNotificationRepository.findByShipIdOrderByAlertTimeDesc(shipId);
    }

    public Page<WeatherAlertNotification> findAlertNotificationsByShipId(Long shipId, Pageable pageable) {
        return alertNotificationRepository.findByShipIdOrderByAlertTimeDesc(shipId, pageable);
    }

    public Optional<WeatherAlertNotification> findAlertNotificationById(Long id) {
        return alertNotificationRepository.findById(id);
    }

    public List<WeatherAlertNotification> findPendingNotifications() {
        return alertNotificationRepository.findByNotifyStatusOrderByAlertTimeDesc("PENDING");
    }

    public List<WeatherAlertNotification> findActiveNotifications() {
        return alertNotificationRepository.findByStatusOrderByAlertTimeDesc("ACTIVE");
    }

    @Transactional
    public WeatherAlertNotification markNotificationAsRead(Long id, String readBy) {
        WeatherAlertNotification notification = alertNotificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("预警通知不存在"));

        notification.setReadBy(readBy);
        notification.setReadTime(LocalDateTime.now());
        notification.setNotifyStatus("READ");

        return alertNotificationRepository.save(notification);
    }

    @Transactional
    public WeatherAlertNotification markNotificationAsSent(Long id) {
        WeatherAlertNotification notification = alertNotificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("预警通知不存在"));

        notification.setNotifyStatus("SENT");
        notification.setNotifyTime(LocalDateTime.now());

        return alertNotificationRepository.save(notification);
    }

    @Transactional
    public WeatherAlertNotification dismissNotification(Long id, String reason) {
        WeatherAlertNotification notification = alertNotificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("预警通知不存在"));

        notification.setStatus("DISMISSED");
        if (reason != null) {
            if (notification.getDescription() != null) {
                notification.setDescription(notification.getDescription() + " - 解除原因: " + reason);
            } else {
                notification.setDescription("解除原因: " + reason);
            }
        }

        return alertNotificationRepository.save(notification);
    }

    public Map<String, Object> getWeatherStatistics(Long shipId, LocalDateTime startTime, LocalDateTime endTime) {
        List<WeatherData> dataList;
        if (shipId != null) {
            dataList = weatherDataRepository.findByShipIdAndObservationTimeBetweenOrderByObservationTimeDesc(shipId, startTime, endTime);
        } else {
            dataList = weatherDataRepository.findByObservationTimeBetweenOrderByObservationTimeDesc(startTime, endTime);
        }

        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalRecords", dataList.size());

        if (dataList.isEmpty()) {
            return statistics;
        }

        BigDecimal maxWindSpeed = BigDecimal.ZERO;
        BigDecimal minWindSpeed = null;
        BigDecimal avgWindSpeed = BigDecimal.ZERO;

        BigDecimal maxWaveHeight = BigDecimal.ZERO;
        BigDecimal minWaveHeight = null;
        BigDecimal avgWaveHeight = BigDecimal.ZERO;

        int windCount = 0;
        int waveCount = 0;

        int criticalCount = 0;
        int warningCount = 0;
        int normalCount = 0;

        for (WeatherData data : dataList) {
            if (data.getWindSpeed() != null) {
                maxWindSpeed = maxWindSpeed.max(data.getWindSpeed());
                if (minWindSpeed == null || data.getWindSpeed().compareTo(minWindSpeed) < 0) {
                    minWindSpeed = data.getWindSpeed();
                }
                avgWindSpeed = avgWindSpeed.add(data.getWindSpeed());
                windCount++;
            }

            if (data.getWaveHeight() != null) {
                maxWaveHeight = maxWaveHeight.max(data.getWaveHeight());
                if (minWaveHeight == null || data.getWaveHeight().compareTo(minWaveHeight) < 0) {
                    minWaveHeight = data.getWaveHeight();
                }
                avgWaveHeight = avgWaveHeight.add(data.getWaveHeight());
                waveCount++;
            }

            if ("CRITICAL".equals(data.getAlertLevel())) {
                criticalCount++;
            } else if ("WARNING".equals(data.getAlertLevel())) {
                warningCount++;
            } else {
                normalCount++;
            }
        }

        if (windCount > 0) {
            avgWindSpeed = avgWindSpeed.divide(BigDecimal.valueOf(windCount), 2, BigDecimal.ROUND_HALF_UP);
        }
        if (waveCount > 0) {
            avgWaveHeight = avgWaveHeight.divide(BigDecimal.valueOf(waveCount), 2, BigDecimal.ROUND_HALF_UP);
        }

        statistics.put("maxWindSpeed", maxWindSpeed);
        statistics.put("minWindSpeed", minWindSpeed);
        statistics.put("avgWindSpeed", avgWindSpeed);
        statistics.put("maxWaveHeight", maxWaveHeight);
        statistics.put("minWaveHeight", minWaveHeight);
        statistics.put("avgWaveHeight", avgWaveHeight);
        statistics.put("criticalCount", criticalCount);
        statistics.put("warningCount", warningCount);
        statistics.put("normalCount", normalCount);

        return statistics;
    }
}
