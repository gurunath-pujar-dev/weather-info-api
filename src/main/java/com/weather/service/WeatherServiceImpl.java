package com.weather.service;

import com.weather.dto.*;
import com.weather.entity.PincodeLocation;
import com.weather.entity.WeatherInfo;
import com.weather.repository.PincodeLocationRepository;
import com.weather.repository.WeatherInfoRepository;
import com.weather.service.WeatherService;
import com.weather.service.ExternalWeatherService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class WeatherServiceImpl implements WeatherService {
    
    private static final Logger logger = LoggerFactory.getLogger(WeatherServiceImpl.class);
    
    @Autowired
    private WeatherInfoRepository weatherInfoRepository;
    
    @Autowired
    private PincodeLocationRepository pincodeLocationRepository;
    
    @Autowired
    private ExternalWeatherService externalWeatherService;
    
    @Override
    public WeatherResponse getWeatherInfo(WeatherRequest request) {
        logger.info("Getting weather info for pincode: {} and date: {}", 
                   request.getPincode(), request.getForDate());
        
        // Check if weather info exists in database
        Optional<WeatherInfo> existingWeatherInfo = weatherInfoRepository
                .findByPincodeAndWeatherDate(request.getPincode(), request.getForDate());
        
        if (existingWeatherInfo.isPresent()) {
            logger.info("Weather info found in database for pincode: {}", request.getPincode());
            return mapToWeatherResponse(existingWeatherInfo.get(), true);
        }
        
        // Get location info (from DB or external API)
        PincodeLocation location = getOrCreatePincodeLocation(request.getPincode());
        
        // Fetch weather info from external API
        OpenWeatherResponse weatherData = externalWeatherService
                .getCurrentWeather(location.getLatitude(), location.getLongitude());
        
        // Save weather info to database
        WeatherInfo weatherInfo = createWeatherInfo(request.getPincode(), 
                                                   request.getForDate(), weatherData);
        weatherInfoRepository.save(weatherInfo);
        
        WeatherResponse response = mapToWeatherResponse(weatherInfo, false);
        response.setCityName(location.getCityName());
        
        return response;
    }
    
    private PincodeLocation getOrCreatePincodeLocation(String pincode) {
        Optional<PincodeLocation> existingLocation = pincodeLocationRepository.findByPincode(pincode);
        
        if (existingLocation.isPresent()) {
            logger.info("Location found in database for pincode: {}", pincode);
            return existingLocation.get();
        }
        
        logger.info("Fetching location from external API for pincode: {}", pincode);
        LocationResponse locationData = externalWeatherService.getLocationByPincode(pincode);
        
        PincodeLocation location = new PincodeLocation(pincode, locationData.getLat(), locationData.getLon());
        location.setCityName(locationData.getName());
        location.setStateName(locationData.getState());
        location.setCountryCode(locationData.getCountry());
        
        return pincodeLocationRepository.save(location);
    }
    
    private WeatherInfo createWeatherInfo(String pincode, java.time.LocalDate date, 
                                         OpenWeatherResponse weatherData) {
        WeatherInfo weatherInfo = new WeatherInfo();
        weatherInfo.setPincode(pincode);
        weatherInfo.setWeatherDate(date);
        
        if (weatherData.getMain() != null) {
            weatherInfo.setTemperature(weatherData.getMain().getTemp());
            weatherInfo.setFeelsLike(weatherData.getMain().getFeelsLike());
            weatherInfo.setTempMin(weatherData.getMain().getTempMin());
            weatherInfo.setTempMax(weatherData.getMain().getTempMax());
            weatherInfo.setPressure(weatherData.getMain().getPressure());
            weatherInfo.setHumidity(weatherData.getMain().getHumidity());
        }
        
        if (weatherData.getWeather() != null && !weatherData.getWeather().isEmpty()) {
            weatherInfo.setMainWeather(weatherData.getWeather().get(0).getMain());
            weatherInfo.setDescription(weatherData.getWeather().get(0).getDescription());
        }
        
        if (weatherData.getWind() != null) {
            weatherInfo.setWindSpeed(weatherData.getWind().getSpeed());
            weatherInfo.setWindDeg(weatherData.getWind().getDeg());
        }
        
        if (weatherData.getClouds() != null) {
            weatherInfo.setCloudiness(weatherData.getClouds().getAll());
        }
        
        weatherInfo.setVisibility(weatherData.getVisibility());
        
        return weatherInfo;
    }
    
    private WeatherResponse mapToWeatherResponse(WeatherInfo weatherInfo, boolean fromCache) {
        WeatherResponse response = new WeatherResponse();
        response.setPincode(weatherInfo.getPincode());
        response.setDate(weatherInfo.getWeatherDate());
        response.setTemperature(weatherInfo.getTemperature());
        response.setFeelsLike(weatherInfo.getFeelsLike());
        response.setTempMin(weatherInfo.getTempMin());
        response.setTempMax(weatherInfo.getTempMax());
        response.setPressure(weatherInfo.getPressure());
        response.setHumidity(weatherInfo.getHumidity());
        response.setDescription(weatherInfo.getDescription());
        response.setMainWeather(weatherInfo.getMainWeather());
        response.setWindSpeed(weatherInfo.getWindSpeed());
        response.setWindDeg(weatherInfo.getWindDeg());
        response.setVisibility(weatherInfo.getVisibility());
        response.setCloudiness(weatherInfo.getCloudiness());
        response.setFromCache(fromCache);
        
        return response;
    }
}