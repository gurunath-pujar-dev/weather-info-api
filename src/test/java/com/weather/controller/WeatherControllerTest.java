package com.weather.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.weather.dto.WeatherRequest;
import com.weather.dto.WeatherResponse;
import com.weather.service.WeatherService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WeatherController.class)
class WeatherControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private WeatherService weatherService;

    @Autowired
    private ObjectMapper objectMapper;

    private WeatherRequest validRequest;
    private WeatherResponse mockResponse;

    @BeforeEach
    void setUp() {
        validRequest = new WeatherRequest("411014", LocalDate.of(2020, 10, 15));
        
        mockResponse = new WeatherResponse();
        mockResponse.setPincode("411014");
        mockResponse.setDate(LocalDate.of(2020, 10, 15));
        mockResponse.setTemperature(25.5);
        mockResponse.setHumidity(65);
        mockResponse.setDescription("Clear sky");
        mockResponse.setFromCache(false);
    }

    @Test
    void testGetWeatherInfo_ValidRequest_ShouldReturnWeatherResponse() throws Exception {
        when(weatherService.getWeatherInfo(any(WeatherRequest.class))).thenReturn(mockResponse);

        mockMvc.perform(post("/api/v1/weather/info")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pincode").value("411014"))
                .andExpect(jsonPath("$.temperature").value(25.5))
                .andExpect(jsonPath("$.humidity").value(65))
                .andExpect(jsonPath("$.description").value("Clear sky"))
                .andExpect(jsonPath("$.fromCache").value(false));
    }

    @Test
    void testGetWeatherInfo_InvalidPincode_ShouldReturnBadRequest() throws Exception {
        WeatherRequest invalidRequest = new WeatherRequest("12345", LocalDate.of(2020, 10, 15));

        mockMvc.perform(post("/api/v1/weather/info")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testGetWeatherInfo_MissingDate_ShouldReturnBadRequest() throws Exception {
        WeatherRequest invalidRequest = new WeatherRequest("411014", null);

        mockMvc.perform(post("/api/v1/weather/info")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testHealthCheck_ShouldReturnOk() throws Exception {
        mockMvc.perform(get("/api/v1/weather/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("Weather API is running successfully!"));
    }
}