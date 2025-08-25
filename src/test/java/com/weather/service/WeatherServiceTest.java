package com.weather.service;

import com.weather.dto.LocationResponse;
import com.weather.dto.OpenWeatherResponse;
import com.weather.dto.WeatherRequest;
import com.weather.dto.WeatherResponse;
import com.weather.entity.PincodeLocation;
import com.weather.entity.WeatherInfo;
import com.weather.repository.PincodeLocationRepository;
import com.weather.repository.WeatherInfoRepository;
import com.weather.service.WeatherServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WeatherServiceTest {

    @Mock
    private WeatherInfoRepository weatherInfoRepository;

    @Mock
    private PincodeLocationRepository pincodeLocationRepository;

    @Mock
    private ExternalWeatherService externalWeatherService;

    @InjectMocks
    private WeatherServiceImpl weatherService;

    private WeatherRequest weatherRequest;
    private WeatherInfo weatherInfo;
    private PincodeLocation pincodeLocation;
    private OpenWeatherResponse openWeatherResponse;
    private LocationResponse locationResponse;

    @BeforeEach
    void setUp() {
        weatherRequest = new WeatherRequest("411014", LocalDate.of(2020, 10, 15));
        
        weatherInfo = new WeatherInfo();
        weatherInfo.setPincode("411014");
        weatherInfo.setWeatherDate(LocalDate.of(2020, 10, 15));
        weatherInfo.setTemperature(25.5);
        weatherInfo.setHumidity(65);
        weatherInfo.setDescription("Clear sky");
        
        pincodeLocation = new PincodeLocation("411014", 18.5204, 73.8567);
        pincodeLocation.setCityName("Pune");
        
        // Setup OpenWeatherResponse
        openWeatherResponse = new OpenWeatherResponse();
        OpenWeatherResponse.Main main = new OpenWeatherResponse.Main();
        main.setTemp(25.5);
        main.setHumidity(65);
        openWeatherResponse.setMain(main);
        
        locationResponse = new LocationResponse();
        locationResponse.setLat(18.5204);
        locationResponse.setLon(73.8567);
        locationResponse.setName("Pune");
    }

    @Test
    void testGetWeatherInfo_ExistingData_ShouldReturnFromCache() {
        when(weatherInfoRepository.findByPincodeAndWeatherDate("411014", LocalDate.of(2020, 10, 15)))
                .thenReturn(Optional.of(weatherInfo));

        WeatherResponse result = weatherService.getWeatherInfo(weatherRequest);

        assertNotNull(result);
        assertEquals("411014", result.getPincode());
        assertEquals(25.5, result.getTemperature());
        assertTrue(result.isFromCache());
        
        verify(weatherInfoRepository).findByPincodeAndWeatherDate("411014", LocalDate.of(2020, 10, 15));
        verifyNoInteractions(externalWeatherService);
    }

    @Test
    void testGetWeatherInfo_NewData_ShouldFetchFromExternalAPI() {
        when(weatherInfoRepository.findByPincodeAndWeatherDate(anyString(), any(LocalDate.class)))
                .thenReturn(Optional.empty());
        when(pincodeLocationRepository.findByPincode("411014"))
                .thenReturn(Optional.of(pincodeLocation));
        when(externalWeatherService.getCurrentWeather(anyDouble(), anyDouble()))
                .thenReturn(openWeatherResponse);
        when(weatherInfoRepository.save(any(WeatherInfo.class)))
                .thenReturn(weatherInfo);

        WeatherResponse result = weatherService.getWeatherInfo(weatherRequest);

        assertNotNull(result);
        assertEquals("411014", result.getPincode());
        assertFalse(result.isFromCache());
        
        verify(externalWeatherService).getCurrentWeather(18.5204, 73.8567);
        verify(weatherInfoRepository).save(any(WeatherInfo.class));
    }

    @Test
    void testGetWeatherInfo_NewPincode_ShouldFetchLocationAndWeather() {
        when(weatherInfoRepository.findByPincodeAndWeatherDate(anyString(), any(LocalDate.class)))
                .thenReturn(Optional.empty());
        when(pincodeLocationRepository.findByPincode("411014"))
                .thenReturn(Optional.empty());
        when(externalWeatherService.getLocationByPincode("411014"))
                .thenReturn(locationResponse);
        when(pincodeLocationRepository.save(any(PincodeLocation.class)))
                .thenReturn(pincodeLocation);
        when(externalWeatherService.getCurrentWeather(anyDouble(), anyDouble()))
                .thenReturn(openWeatherResponse);
        when(weatherInfoRepository.save(any(WeatherInfo.class)))
                .thenReturn(weatherInfo);

        WeatherResponse result = weatherService.getWeatherInfo(weatherRequest);

        assertNotNull(result);
        assertEquals("411014", result.getPincode());
        assertFalse(result.isFromCache());
        
        verify(externalWeatherService).getLocationByPincode("411014");
        verify(pincodeLocationRepository).save(any(PincodeLocation.class));
        verify(externalWeatherService).getCurrentWeather(18.5204, 73.8567);
        verify(weatherInfoRepository).save(any(WeatherInfo.class));
    }
}