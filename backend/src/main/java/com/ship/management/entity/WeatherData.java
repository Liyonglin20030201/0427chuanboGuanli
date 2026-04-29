package com.ship.management.entity;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "weather_data")
public class WeatherData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String dataSource;

    private LocalDateTime observationTime;

    private BigDecimal latitude;

    private BigDecimal longitude;

    private String locationName;

    private BigDecimal windSpeed;

    private String windDirection;

    private BigDecimal windGust;

    private BigDecimal waveHeight;

    private BigDecimal wavePeriod;

    private String waveDirection;

    private BigDecimal visibility;

    private BigDecimal airTemperature;

    private BigDecimal waterTemperature;

    private BigDecimal pressure;

    private String weatherCondition;

    private String precipitation;

    private String typhoonName;

    private BigDecimal typhoonLatitude;

    private BigDecimal typhoonLongitude;

    private BigDecimal typhoonRadius;

    private BigDecimal typhoonWindSpeed;

    private String typhoonDirection;

    private BigDecimal typhoonForecastRadius;

    private String alertLevel;

    private String status;

    private String description;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ship_id")
    private Ship ship;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = "ACTIVE";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDataSource() {
        return dataSource;
    }

    public void setDataSource(String dataSource) {
        this.dataSource = dataSource;
    }

    public LocalDateTime getObservationTime() {
        return observationTime;
    }

    public void setObservationTime(LocalDateTime observationTime) {
        this.observationTime = observationTime;
    }

    public BigDecimal getLatitude() {
        return latitude;
    }

    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude;
    }

    public String getLocationName() {
        return locationName;
    }

    public void setLocationName(String locationName) {
        this.locationName = locationName;
    }

    public BigDecimal getWindSpeed() {
        return windSpeed;
    }

    public void setWindSpeed(BigDecimal windSpeed) {
        this.windSpeed = windSpeed;
    }

    public String getWindDirection() {
        return windDirection;
    }

    public void setWindDirection(String windDirection) {
        this.windDirection = windDirection;
    }

    public BigDecimal getWindGust() {
        return windGust;
    }

    public void setWindGust(BigDecimal windGust) {
        this.windGust = windGust;
    }

    public BigDecimal getWaveHeight() {
        return waveHeight;
    }

    public void setWaveHeight(BigDecimal waveHeight) {
        this.waveHeight = waveHeight;
    }

    public BigDecimal getWavePeriod() {
        return wavePeriod;
    }

    public void setWavePeriod(BigDecimal wavePeriod) {
        this.wavePeriod = wavePeriod;
    }

    public String getWaveDirection() {
        return waveDirection;
    }

    public void setWaveDirection(String waveDirection) {
        this.waveDirection = waveDirection;
    }

    public BigDecimal getVisibility() {
        return visibility;
    }

    public void setVisibility(BigDecimal visibility) {
        this.visibility = visibility;
    }

    public BigDecimal getAirTemperature() {
        return airTemperature;
    }

    public void setAirTemperature(BigDecimal airTemperature) {
        this.airTemperature = airTemperature;
    }

    public BigDecimal getWaterTemperature() {
        return waterTemperature;
    }

    public void setWaterTemperature(BigDecimal waterTemperature) {
        this.waterTemperature = waterTemperature;
    }

    public BigDecimal getPressure() {
        return pressure;
    }

    public void setPressure(BigDecimal pressure) {
        this.pressure = pressure;
    }

    public String getWeatherCondition() {
        return weatherCondition;
    }

    public void setWeatherCondition(String weatherCondition) {
        this.weatherCondition = weatherCondition;
    }

    public String getPrecipitation() {
        return precipitation;
    }

    public void setPrecipitation(String precipitation) {
        this.precipitation = precipitation;
    }

    public String getTyphoonName() {
        return typhoonName;
    }

    public void setTyphoonName(String typhoonName) {
        this.typhoonName = typhoonName;
    }

    public BigDecimal getTyphoonLatitude() {
        return typhoonLatitude;
    }

    public void setTyphoonLatitude(BigDecimal typhoonLatitude) {
        this.typhoonLatitude = typhoonLatitude;
    }

    public BigDecimal getTyphoonLongitude() {
        return typhoonLongitude;
    }

    public void setTyphoonLongitude(BigDecimal typhoonLongitude) {
        this.typhoonLongitude = typhoonLongitude;
    }

    public BigDecimal getTyphoonRadius() {
        return typhoonRadius;
    }

    public void setTyphoonRadius(BigDecimal typhoonRadius) {
        this.typhoonRadius = typhoonRadius;
    }

    public BigDecimal getTyphoonWindSpeed() {
        return typhoonWindSpeed;
    }

    public void setTyphoonWindSpeed(BigDecimal typhoonWindSpeed) {
        this.typhoonWindSpeed = typhoonWindSpeed;
    }

    public String getTyphoonDirection() {
        return typhoonDirection;
    }

    public void setTyphoonDirection(String typhoonDirection) {
        this.typhoonDirection = typhoonDirection;
    }

    public BigDecimal getTyphoonForecastRadius() {
        return typhoonForecastRadius;
    }

    public void setTyphoonForecastRadius(BigDecimal typhoonForecastRadius) {
        this.typhoonForecastRadius = typhoonForecastRadius;
    }

    public String getAlertLevel() {
        return alertLevel;
    }

    public void setAlertLevel(String alertLevel) {
        this.alertLevel = alertLevel;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Ship getShip() {
        return ship;
    }

    public void setShip(Ship ship) {
        this.ship = ship;
    }
}
