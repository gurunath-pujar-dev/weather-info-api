package com.weather.controller;

import com.weather.dto.WeatherRequest;
import com.weather.dto.WeatherResponse;
import com.weather.service.WeatherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/weather")
@Tag(name = "Weather API", description = "Weather information API for pincodes")
public class WeatherController {
    
    private static final Logger logger = LoggerFactory.getLogger(WeatherController.class);
    
    @Autowired
    private WeatherService weatherService;
    
    @PostMapping("/info")
    @Operation(summary = "Get weather information", 
               description = "Get weather information for a specific pincode and date")
    public ResponseEntity<WeatherResponse> getWeatherInfo(@Valid @RequestBody WeatherRequest request) {
        logger.info("Received weather request for pincode: {} and date: {}", 
                   request.getPincode(), request.getForDate());
        
        WeatherResponse response = weatherService.getWeatherInfo(request);
        
        logger.info("Weather info retrieved successfully for pincode: {}", request.getPincode());
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Check if the weather service is running")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Weather API is running successfully!");
    }
}