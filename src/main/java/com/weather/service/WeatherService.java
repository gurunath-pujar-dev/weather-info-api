package com.weather.service;

import com.weather.dto.WeatherRequest;
import com.weather.dto.WeatherResponse;

public interface WeatherService {
    WeatherResponse getWeatherInfo(WeatherRequest request);
}