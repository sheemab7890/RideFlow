package com.sheemab.project.uber.uberApp.strategies.modifier;

import com.sheemab.project.uber.uberApp.entities.RideRequest;

public interface FareModifier {
    double apply(double currentFare, RideRequest rideRequest);
}

