package com.sheemab.project.uber.uberApp.services.Impl;

import com.sheemab.project.uber.uberApp.services.WeatherService;
import lombok.Data;
import org.locationtech.jts.geom.Point;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

@Service
public class WeatherServiceOpenWeatherImpl implements WeatherService {

    @Value("${weather.api.base-url}")
    private String weatherApiBaseUrl;

    @Value("${weather.api.key}")
    private String apiKey;

    @Override
    public boolean isRaining(Point pickupPoint) {

        try {
            double lat = pickupPoint.getY(); // latitude
            double lon = pickupPoint.getX(); // longitude

            WeatherApiResponseDto responseDto =
                    RestClient.builder()
                            .baseUrl(weatherApiBaseUrl)
                            .build()
                            .get()
                            .uri(uriBuilder -> uriBuilder
                                    .path("/current.json")
                                    .queryParam("key", apiKey)
                                    .queryParam("q", lat + "," + lon)
                                    .build()
                            )
                            .retrieve()
                            .body(WeatherApiResponseDto.class);

            if (responseDto == null || responseDto.getCurrent() == null) {
                return false;
            }

            // ✅ BEST WAY: precipitation > 0 means rain
            return responseDto.getCurrent().getPrecip_mm() > 0;

        } catch (Exception e) {
            throw new RuntimeException(
                    "Error getting data from WeatherAPI: " + e.getMessage()
            );
        }
    }
}

@Data
class WeatherApiResponseDto {
    private CurrentWeather current;
}

@Data
class CurrentWeather {
    private double precip_mm;   // > 0 means raining
    private Condition condition;
}

@Data
class Condition {
    private String text;        // Light rain, Clear, Cloudy
}



