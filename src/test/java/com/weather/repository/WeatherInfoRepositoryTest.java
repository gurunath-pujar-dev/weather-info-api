package com.weather.repository;

import com.weather.entity.WeatherInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class WeatherInfoRepositoryTest {

    @Autowired
    private WeatherInfoRepository weatherInfoRepository;

    private WeatherInfo weatherInfo;

    @BeforeEach
    void setUp() {
        weatherInfo = new WeatherInfo();
        weatherInfo.setPincode("411014");
        weatherInfo.setWeatherDate(LocalDate.of(2020, 10, 15));
        weatherInfo.setTemperature(25.5);
        weatherInfo.setHumidity(65);
        weatherInfo.setDescription("Clear sky");
    }

    @Test
    void testFindByPincodeAndWeatherDate_ExistingData_ShouldReturnWeatherInfo() {
        weatherInfoRepository.save(weatherInfo);

        Optional<WeatherInfo> result = weatherInfoRepository
                .findByPincodeAndWeatherDate("411014", LocalDate.of(2020, 10, 15));

        assertTrue(result.isPresent());
        assertEquals("411014", result.get().getPincode());
        assertEquals(25.5, result.get().getTemperature());
    }

    @Test
    void testFindByPincodeAndWeatherDate_NonExistingData_ShouldReturnEmpty() {
        Optional<WeatherInfo> result = weatherInfoRepository
                .findByPincodeAndWeatherDate("111111", LocalDate.of(2020, 10, 15));

        assertFalse(result.isPresent());
    }
}