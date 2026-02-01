package com.sheemab.project.uber.uberApp.strategies.modifier;

import com.sheemab.project.uber.uberApp.entities.RideRequest;
import com.sheemab.project.uber.uberApp.services.WeatherService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RainFareModifier implements FareModifier {

    private final WeatherService weatherService;

    private static final double RAIN_FACTOR = 1.2;

    @Override
    public double apply(double currentFare, RideRequest rideRequest) {

        if (weatherService.isRaining(
                rideRequest.getPickupLocation())) {
            return currentFare * RAIN_FACTOR;
        }

        return currentFare;
    }
}

