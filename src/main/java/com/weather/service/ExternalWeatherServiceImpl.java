package com.weather.service;

import com.weather.dto.LocationResponse;
import com.weather.dto.OpenWeatherResponse;
import com.weather.exception.WeatherServiceException;
import com.weather.service.ExternalWeatherService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class ExternalWeatherServiceImpl implements ExternalWeatherService {
    
    private static final Logger logger = LoggerFactory.getLogger(ExternalWeatherServiceImpl.class);
    
    @Value("${weather.api.key}")
    private String apiKey;
    
    @Value("${weather.api.base-url}")
    private String baseUrl;
    
    @Value("${weather.api.geo-url}")
    private String geoUrl;
    
    private final RestTemplate restTemplate = new RestTemplate();
    
    @Override
    public LocationResponse getLocationByPincode(String pincode) {
        try {
            String url = String.format("%s/zip?zip=%s,IN&appid=%s", geoUrl, pincode, apiKey);
            logger.info("Calling geocoding API: {}", url);
            
            ResponseEntity<LocationResponse> response = restTemplate.getForEntity(url, LocationResponse.class);
            return response.getBody();
        } catch (Exception e) {
            logger.error("Error fetching location for pincode: {}", pincode, e);
            throw new WeatherServiceException("Failed to fetch location for pincode: " + pincode, e);
        }
    }
    
    @Override
    public OpenWeatherResponse getCurrentWeather(Double lat, Double lon) {
        try {
            String url = String.format("%s/weather?lat=%f&lon=%f&appid=%s&units=metric", 
                                     baseUrl, lat, lon, apiKey);
            logger.info("Calling weather API: {}", url);
            
            ResponseEntity<OpenWeatherResponse> response = restTemplate.getForEntity(url, OpenWeatherResponse.class);
            return response.getBody();
        } catch (Exception e) {
            logger.error("Error fetching weather for lat: {}, lon: {}", lat, lon, e);
            throw new WeatherServiceException("Failed to fetch weather data", e);
        }
    }
}