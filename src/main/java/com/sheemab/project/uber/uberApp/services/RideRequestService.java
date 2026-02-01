package com.sheemab.project.uber.uberApp.services;

import com.sheemab.project.uber.uberApp.entities.RideRequest;

public interface RideRequestService {

    RideRequest findRideRequestById(Long rideRequestId);


    void update(RideRequest rideRequest);
}
