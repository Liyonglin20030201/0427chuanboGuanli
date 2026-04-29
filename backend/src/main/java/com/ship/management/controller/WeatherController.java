package com.ship.management.controller;

import com.ship.management.entity.WeatherAlertNotification;
import com.ship.management.entity.WeatherAlertSetting;
import com.ship.management.entity.WeatherData;
import com.ship.management.service.WeatherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/weather")
@CrossOrigin(origins = "*")
public class WeatherController {

    @Autowired
    private WeatherService weatherService;

    @GetMapping("/data")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<Map<String, Object>> getAllWeatherData(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<WeatherData> dataPage = weatherService.findAllWeatherData(pageable);

        Map<String, Object> response = new HashMap<>();
        response.put("data", dataPage.getContent());
        response.put("currentPage", dataPage.getNumber());
        response.put("totalItems", dataPage.getTotalElements());
        response.put("totalPages", dataPage.getTotalPages());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/data/ship/{shipId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<WeatherData>> getWeatherDataByShip(@PathVariable Long shipId) {
        List<WeatherData> dataList = weatherService.findWeatherDataByShipId(shipId);
        return ResponseEntity.ok(dataList);
    }

    @GetMapping("/data/ship/{shipId}/page")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<Map<String, Object>> getWeatherDataByShipPaged(
            @PathVariable Long shipId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<WeatherData> dataPage = weatherService.findWeatherDataByShipId(shipId, pageable);

        Map<String, Object> response = new HashMap<>();
        response.put("data", dataPage.getContent());
        response.put("currentPage", dataPage.getNumber());
        response.put("totalItems", dataPage.getTotalElements());
        response.put("totalPages", dataPage.getTotalPages());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/data/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<WeatherData> getWeatherDataById(@PathVariable Long id) {
        Optional<WeatherData> data = weatherService.findWeatherDataById(id);
        return data.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/data/time-range")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<WeatherData>> getWeatherDataByTimeRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        List<WeatherData> dataList = weatherService.findWeatherDataByTimeRange(startTime, endTime);
        return ResponseEntity.ok(dataList);
    }

    @GetMapping("/data/typhoon")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<WeatherData>> getTyphoonData() {
        List<WeatherData> dataList = weatherService.findTyphoonData();
        return ResponseEntity.ok(dataList);
    }

    @GetMapping("/data/alert-level/{alertLevel}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<WeatherData>> getWeatherDataByAlertLevel(@PathVariable String alertLevel) {
        List<WeatherData> dataList = weatherService.findAlertLevelData(alertLevel);
        return ResponseEntity.ok(dataList);
    }

    @PostMapping("/data/ship/{shipId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> createWeatherData(
            @PathVariable Long shipId,
            @RequestBody Map<String, Object> request) {
        try {
            WeatherData weatherData = new WeatherData();
            
            if (request.get("dataSource") != null) {
                weatherData.setDataSource((String) request.get("dataSource"));
            }
            if (request.get("latitude") != null) {
                weatherData.setLatitude(new BigDecimal(request.get("latitude").toString()));
            }
            if (request.get("longitude") != null) {
                weatherData.setLongitude(new BigDecimal(request.get("longitude").toString()));
            }
            if (request.get("locationName") != null) {
                weatherData.setLocationName((String) request.get("locationName"));
            }
            if (request.get("windSpeed") != null) {
                weatherData.setWindSpeed(new BigDecimal(request.get("windSpeed").toString()));
            }
            if (request.get("windDirection") != null) {
                weatherData.setWindDirection((String) request.get("windDirection"));
            }
            if (request.get("windGust") != null) {
                weatherData.setWindGust(new BigDecimal(request.get("windGust").toString()));
            }
            if (request.get("waveHeight") != null) {
                weatherData.setWaveHeight(new BigDecimal(request.get("waveHeight").toString()));
            }
            if (request.get("wavePeriod") != null) {
                weatherData.setWavePeriod(new BigDecimal(request.get("wavePeriod").toString()));
            }
            if (request.get("waveDirection") != null) {
                weatherData.setWaveDirection((String) request.get("waveDirection"));
            }
            if (request.get("visibility") != null) {
                weatherData.setVisibility(new BigDecimal(request.get("visibility").toString()));
            }
            if (request.get("airTemperature") != null) {
                weatherData.setAirTemperature(new BigDecimal(request.get("airTemperature").toString()));
            }
            if (request.get("waterTemperature") != null) {
                weatherData.setWaterTemperature(new BigDecimal(request.get("waterTemperature").toString()));
            }
            if (request.get("pressure") != null) {
                weatherData.setPressure(new BigDecimal(request.get("pressure").toString()));
            }
            if (request.get("weatherCondition") != null) {
                weatherData.setWeatherCondition((String) request.get("weatherCondition"));
            }
            if (request.get("precipitation") != null) {
                weatherData.setPrecipitation((String) request.get("precipitation"));
            }
            if (request.get("typhoonName") != null) {
                weatherData.setTyphoonName((String) request.get("typhoonName"));
            }
            if (request.get("typhoonLatitude") != null) {
                weatherData.setTyphoonLatitude(new BigDecimal(request.get("typhoonLatitude").toString()));
            }
            if (request.get("typhoonLongitude") != null) {
                weatherData.setTyphoonLongitude(new BigDecimal(request.get("typhoonLongitude").toString()));
            }
            if (request.get("typhoonRadius") != null) {
                weatherData.setTyphoonRadius(new BigDecimal(request.get("typhoonRadius").toString()));
            }
            if (request.get("typhoonWindSpeed") != null) {
                weatherData.setTyphoonWindSpeed(new BigDecimal(request.get("typhoonWindSpeed").toString()));
            }
            if (request.get("typhoonDirection") != null) {
                weatherData.setTyphoonDirection((String) request.get("typhoonDirection"));
            }
            if (request.get("typhoonForecastRadius") != null) {
                weatherData.setTyphoonForecastRadius(new BigDecimal(request.get("typhoonForecastRadius").toString()));
            }
            if (request.get("description") != null) {
                weatherData.setDescription((String) request.get("description"));
            }

            WeatherData savedData = weatherService.saveWeatherData(weatherData, shipId);
            return ResponseEntity.ok(savedData);
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @GetMapping("/settings")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<WeatherAlertSetting>> getAllAlertSettings() {
        List<WeatherAlertSetting> settings = weatherService.findAllAlertSettings();
        return ResponseEntity.ok(settings);
    }

    @GetMapping("/settings/ship/{shipId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<WeatherAlertSetting>> getAlertSettingsByShip(@PathVariable Long shipId) {
        List<WeatherAlertSetting> settings = weatherService.findAlertSettingsByShipId(shipId);
        return ResponseEntity.ok(settings);
    }

    @GetMapping("/settings/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<WeatherAlertSetting> getAlertSettingById(@PathVariable Long id) {
        Optional<WeatherAlertSetting> setting = weatherService.findAlertSettingById(id);
        return setting.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/settings")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> createAlertSetting(
            @RequestBody Map<String, Object> request) {
        try {
            WeatherAlertSetting setting = new WeatherAlertSetting();
            
            if (request.get("settingName") != null) {
                setting.setSettingName((String) request.get("settingName"));
            }
            if (request.get("windSpeedThreshold") != null) {
                setting.setWindSpeedThreshold(new BigDecimal(request.get("windSpeedThreshold").toString()));
            }
            if (request.get("waveHeightThreshold") != null) {
                setting.setWaveHeightThreshold(new BigDecimal(request.get("waveHeightThreshold").toString()));
            }
            if (request.get("visibilityThreshold") != null) {
                setting.setVisibilityThreshold(new BigDecimal(request.get("visibilityThreshold").toString()));
            }
            if (request.get("typhoonRadiusThreshold") != null) {
                setting.setTyphoonRadiusThreshold(new BigDecimal(request.get("typhoonRadiusThreshold").toString()));
            }
            if (request.get("airTempHighThreshold") != null) {
                setting.setAirTempHighThreshold(new BigDecimal(request.get("airTempHighThreshold").toString()));
            }
            if (request.get("airTempLowThreshold") != null) {
                setting.setAirTempLowThreshold(new BigDecimal(request.get("airTempLowThreshold").toString()));
            }
            if (request.get("waterTempThreshold") != null) {
                setting.setWaterTempThreshold(new BigDecimal(request.get("waterTempThreshold").toString()));
            }
            if (request.get("alertLevel") != null) {
                setting.setAlertLevel((String) request.get("alertLevel"));
            }
            if (request.get("enabled") != null) {
                setting.setEnabled((Boolean) request.get("enabled"));
            }
            if (request.get("notifyUsers") != null) {
                setting.setNotifyUsers((String) request.get("notifyUsers"));
            }
            if (request.get("notifyChannels") != null) {
                setting.setNotifyChannels((String) request.get("notifyChannels"));
            }
            if (request.get("description") != null) {
                setting.setDescription((String) request.get("description"));
            }

            Long shipId = request.get("shipId") != null ? 
                ((Number) request.get("shipId")).longValue() : null;

            WeatherAlertSetting savedSetting = weatherService.saveAlertSetting(setting, shipId);
            return ResponseEntity.ok(savedSetting);
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @PutMapping("/settings/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> updateAlertSetting(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        try {
            WeatherAlertSetting settingDetails = new WeatherAlertSetting();
            
            if (request.get("settingName") != null) {
                settingDetails.setSettingName((String) request.get("settingName"));
            }
            if (request.get("windSpeedThreshold") != null) {
                settingDetails.setWindSpeedThreshold(new BigDecimal(request.get("windSpeedThreshold").toString()));
            }
            if (request.get("waveHeightThreshold") != null) {
                settingDetails.setWaveHeightThreshold(new BigDecimal(request.get("waveHeightThreshold").toString()));
            }
            if (request.get("visibilityThreshold") != null) {
                settingDetails.setVisibilityThreshold(new BigDecimal(request.get("visibilityThreshold").toString()));
            }
            if (request.get("typhoonRadiusThreshold") != null) {
                settingDetails.setTyphoonRadiusThreshold(new BigDecimal(request.get("typhoonRadiusThreshold").toString()));
            }
            if (request.get("alertLevel") != null) {
                settingDetails.setAlertLevel((String) request.get("alertLevel"));
            }
            if (request.get("enabled") != null) {
                settingDetails.setEnabled((Boolean) request.get("enabled"));
            }
            if (request.get("notifyUsers") != null) {
                settingDetails.setNotifyUsers((String) request.get("notifyUsers"));
            }
            if (request.get("notifyChannels") != null) {
                settingDetails.setNotifyChannels((String) request.get("notifyChannels"));
            }
            if (request.get("description") != null) {
                settingDetails.setDescription((String) request.get("description"));
            }

            Long shipId = request.get("shipId") != null ? 
                ((Number) request.get("shipId")).longValue() : null;

            WeatherAlertSetting updatedSetting = weatherService.updateAlertSetting(id, settingDetails, shipId);
            return ResponseEntity.ok(updatedSetting);
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @DeleteMapping("/settings/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteAlertSetting(@PathVariable Long id) {
        Optional<WeatherAlertSetting> setting = weatherService.findAlertSettingById(id);
        if (setting.isPresent()) {
            weatherService.deleteAlertSetting(id);
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/notifications")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<Map<String, Object>> getAllAlertNotifications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<WeatherAlertNotification> notificationPage = weatherService.findAllAlertNotifications(pageable);

        Map<String, Object> response = new HashMap<>();
        response.put("notifications", notificationPage.getContent());
        response.put("currentPage", notificationPage.getNumber());
        response.put("totalItems", notificationPage.getTotalElements());
        response.put("totalPages", notificationPage.getTotalPages());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/notifications/ship/{shipId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<WeatherAlertNotification>> getNotificationsByShip(@PathVariable Long shipId) {
        List<WeatherAlertNotification> notifications = weatherService.findAlertNotificationsByShipId(shipId);
        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/notifications/ship/{shipId}/page")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<Map<String, Object>> getNotificationsByShipPaged(
            @PathVariable Long shipId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<WeatherAlertNotification> notificationPage = weatherService.findAlertNotificationsByShipId(shipId, pageable);

        Map<String, Object> response = new HashMap<>();
        response.put("notifications", notificationPage.getContent());
        response.put("currentPage", notificationPage.getNumber());
        response.put("totalItems", notificationPage.getTotalElements());
        response.put("totalPages", notificationPage.getTotalPages());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/notifications/pending")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<WeatherAlertNotification>> getPendingNotifications() {
        List<WeatherAlertNotification> notifications = weatherService.findPendingNotifications();
        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/notifications/active")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<List<WeatherAlertNotification>> getActiveNotifications() {
        List<WeatherAlertNotification> notifications = weatherService.findActiveNotifications();
        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/notifications/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<WeatherAlertNotification> getNotificationById(@PathVariable Long id) {
        Optional<WeatherAlertNotification> notification = weatherService.findAlertNotificationById(id);
        return notification.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/notifications/{id}/read")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<?> markNotificationAsRead(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, Object> request) {
        try {
            String readBy = request != null && request.get("readBy") != null ? 
                (String) request.get("readBy") : "SYSTEM";
            WeatherAlertNotification notification = weatherService.markNotificationAsRead(id, readBy);
            return ResponseEntity.ok(notification);
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @PutMapping("/notifications/{id}/sent")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> markNotificationAsSent(@PathVariable Long id) {
        try {
            WeatherAlertNotification notification = weatherService.markNotificationAsSent(id);
            return ResponseEntity.ok(notification);
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @PutMapping("/notifications/{id}/dismiss")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> dismissNotification(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, Object> request) {
        try {
            String reason = request != null && request.get("reason") != null ? 
                (String) request.get("reason") : null;
            WeatherAlertNotification notification = weatherService.dismissNotification(id, reason);
            return ResponseEntity.ok(notification);
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER')")
    public ResponseEntity<Map<String, Object>> getWeatherStatistics(
            @RequestParam(required = false) Long shipId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        Map<String, Object> statistics = weatherService.getWeatherStatistics(shipId, startTime, endTime);
        return ResponseEntity.ok(statistics);
    }
}
