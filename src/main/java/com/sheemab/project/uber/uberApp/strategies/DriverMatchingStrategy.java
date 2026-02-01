package com.sheemab.project.uber.uberApp.strategies;

import com.sheemab.project.uber.uberApp.entities.Driver;
import com.sheemab.project.uber.uberApp.entities.RideRequest;

import java.util.List;

public interface DriverMatchingStrategy {

     List<Driver> findMatchingDriver(RideRequest rideRequest);
}
