package com.sheemab.project.uber.uberApp.services;

import com.sheemab.project.uber.uberApp.DTO.DriverDto;
import com.sheemab.project.uber.uberApp.DTO.RideDto;
import com.sheemab.project.uber.uberApp.DTO.RiderDto;
import com.sheemab.project.uber.uberApp.entities.Driver;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.List;

public interface DriverService {

    RideDto acceptRide(Long rideRequestId);

    RideDto cancelRide(Long rideId);

    RideDto startRide(Long rideId ,String otp);

    RideDto endRide(Long rideId);

    void driverArrived(Long rideId);

    DriverDto getMyProfile();

    Page<RideDto> getAllMyRides(PageRequest pageRequest);

    Driver getCurrentDriver();

    Driver updateDriverAvailablity(Driver driver , boolean available);

    Driver createNewDriver(Driver driver);
}
