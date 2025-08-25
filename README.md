# Weather Information API

A Spring Boot REST API that provides weather information for Indian pincodes with intelligent caching and optimization.

## Features

- **REST API**: Get weather information by pincode and date
- **Smart Caching**: Optimized database calls - fetches from external APIs only when needed
- **Location Management**: Stores pincode coordinates separately for reuse
- **Weather Data Storage**: Caches weather information to minimize external API calls
- **Comprehensive Testing**: Unit tests and integration tests

## API Endpoints

### Get Weather Information
```bash
POST /api/v1/weather/info
Content-Type: application/json

{
    "pincode": "411014",
    "forDate": "2025-08-23"
}
```

## Database Schema

### pincode_locations
- Stores pincode coordinates and location details
- Prevents repeated geocoding API calls

### weather_info
- Stores weather data for specific pincode and date combinations
- Indexed on pincode and weather_date for fast lookups

## Setup Instructions

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- MySQL 8.0+
- OpenWeatherMap API key

### Configuration

1. **Environment Variables**:
```bash
export DB_USERNAME=weather_user
export DB_PASSWORD=password
export WEATHER_API_KEY=your_openweathermap_api_key
```

2. **Build and Run**:
```bash
mvn clean install
mvn spring-boot:run
```

### API Documentation
Access Swagger UI at: `http://localhost:8080/swagger-ui/index.html`

### Testing with Postman

**Sample Request**:
```bash
POST http://localhost:8080/api/v1/weather/info
Content-Type: application/json

{
    "pincode": "411014",
    "forDate": "2025-08-23"
}
```

**Sample Response**:
```json
{
    "pincode": "411014",
    "date": "2025-08-23",
    "temperature": 25.5,
    "feelsLike": 27.2,
    "tempMin": 22.1,
    "tempMax": 28.9,
    "pressure": 1013,
    "humidity": 65,
    "description": "clear sky",
    "mainWeather": "Clear",
    "windSpeed": 3.5,
    "windDeg": 220,
    "visibility": 10000,
    "cloudiness": 0,
    "cityName": "Pune",
    "fromCache": false
}
```

## Optimization Features

1. **Pincode Location Caching**: Once a pincode's coordinates are fetched, they're stored and reused
2. **Weather Data Caching**: Weather information is stored per pincode per date
3. **Database Indexing**: Optimized queries with proper indexing
4. **Minimal External API Calls**: Only calls external APIs when data doesn't exist

## Testing

Run all tests:
```bash
mvn test
```

Run specific test:
```bash
mvn test -Dtest=WeatherServiceTest
```
