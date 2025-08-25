package com.weather.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class OpenWeatherResponse {
    private Main main;
    private List<Weather> weather;
    private Wind wind;
    private Clouds clouds;
    private Integer visibility;
    private String name;
    
    public static class Main {
        private Double temp;
        @JsonProperty("feels_like")
        private Double feelsLike;
        @JsonProperty("temp_min")
        private Double tempMin;
        @JsonProperty("temp_max")
        private Double tempMax;
        private Integer pressure;
        private Integer humidity;
        
        // Getters and setters
        public Double getTemp() { return temp; }
        public void setTemp(Double temp) { this.temp = temp; }
        
        public Double getFeelsLike() { return feelsLike; }
        public void setFeelsLike(Double feelsLike) { this.feelsLike = feelsLike; }
        
        public Double getTempMin() { return tempMin; }
        public void setTempMin(Double tempMin) { this.tempMin = tempMin; }
        
        public Double getTempMax() { return tempMax; }
        public void setTempMax(Double tempMax) { this.tempMax = tempMax; }
        
        public Integer getPressure() { return pressure; }
        public void setPressure(Integer pressure) { this.pressure = pressure; }
        
        public Integer getHumidity() { return humidity; }
        public void setHumidity(Integer humidity) { this.humidity = humidity; }
    }
    
    public static class Weather {
        private String main;
        private String description;
        
        public String getMain() { return main; }
        public void setMain(String main) { this.main = main; }
        
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }
    
    public static class Wind {
        private Double speed;
        private Integer deg;
        
        public Double getSpeed() { return speed; }
        public void setSpeed(Double speed) { this.speed = speed; }
        
        public Integer getDeg() { return deg; }
        public void setDeg(Integer deg) { this.deg = deg; }
    }
    
    public static class Clouds {
        private Integer all;
        
        public Integer getAll() { return all; }
        public void setAll(Integer all) { this.all = all; }
    }
    
    // Main getters and setters
    public Main getMain() { return main; }
    public void setMain(Main main) { this.main = main; }
    
    public List<Weather> getWeather() { return weather; }
    public void setWeather(List<Weather> weather) { this.weather = weather; }
    
    public Wind getWind() { return wind; }
    public void setWind(Wind wind) { this.wind = wind; }
    
    public Clouds getClouds() { return clouds; }
    public void setClouds(Clouds clouds) { this.clouds = clouds; }
    
    public Integer getVisibility() { return visibility; }
    public void setVisibility(Integer visibility) { this.visibility = visibility; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}