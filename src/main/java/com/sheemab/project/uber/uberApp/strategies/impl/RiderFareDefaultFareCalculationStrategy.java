package com.sheemab.project.uber.uberApp.strategies.impl;

import com.sheemab.project.uber.uberApp.entities.RideRequest;
import com.sheemab.project.uber.uberApp.services.DistanceService;
import com.sheemab.project.uber.uberApp.services.WeatherService;
import com.sheemab.project.uber.uberApp.strategies.RideFareCalculationStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RiderFareDefaultFareCalculationStrategy implements RideFareCalculationStrategy {

    private final DistanceService distanceService;
    private final WeatherService weatherService;

    @Override
    public double calculateFare(RideRequest rideRequest) {
        double distance = distanceService.calculateDistance(
                rideRequest.getPickupLocation() ,
                rideRequest.getDropOffLocation());

        return distance * RIDE_FARE_MULTIPLIER;

    }
}
