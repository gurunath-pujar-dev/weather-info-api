package com.weather.service;

import com.weather.dto.LocationResponse;
import com.weather.dto.OpenWeatherResponse;

public interface ExternalWeatherService {
    LocationResponse getLocationByPincode(String pincode);
    OpenWeatherResponse getCurrentWeather(Double lat, Double lon);
}