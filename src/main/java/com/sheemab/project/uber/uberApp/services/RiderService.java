package com.sheemab.project.uber.uberApp.services;

import com.sheemab.project.uber.uberApp.DTO.DriverDto;
import com.sheemab.project.uber.uberApp.DTO.RideDto;
import com.sheemab.project.uber.uberApp.DTO.RideRequestDto;
import com.sheemab.project.uber.uberApp.DTO.RiderDto;
import com.sheemab.project.uber.uberApp.entities.Rider;
import com.sheemab.project.uber.uberApp.entities.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.List;

public interface RiderService {
    RideRequestDto requestRide(RideRequestDto rideRequestDto);

    RideDto cancelRide(Long rideId);

    RiderDto getMyProfile();

    Page<RideDto> getAllMyRides(PageRequest pageRequest);

    Rider createNewRider(User user);

    Rider getCurrentRider();
}
