package com.sheemab.project.uber.uberApp.services.Impl;

import com.sheemab.project.uber.uberApp.DTO.RideRequestDto;
import com.sheemab.project.uber.uberApp.entities.Driver;
import com.sheemab.project.uber.uberApp.entities.Ride;
import com.sheemab.project.uber.uberApp.entities.RideRequest;
import com.sheemab.project.uber.uberApp.entities.Rider;
import com.sheemab.project.uber.uberApp.entities.enums.RideRequestStatus;
import com.sheemab.project.uber.uberApp.entities.enums.RideStatus;
import com.sheemab.project.uber.uberApp.exception.ResourseNotFoundException;
import com.sheemab.project.uber.uberApp.repositories.RideRepository;
import com.sheemab.project.uber.uberApp.services.RideRequestService;
import com.sheemab.project.uber.uberApp.services.RideService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
@RequiredArgsConstructor
public class RideServiceImpl implements RideService {

    private final RideRepository rideRepository;
    private final RideRequestService rideRequestService;
   private final ModelMapper modelMapper;
    @Override
    public Ride getRideById(Long rideId) {
        return rideRepository.findById(rideId)
                .orElseThrow(()-> new ResourseNotFoundException("Ride not found with id: "+rideId));
    }

    @Override
    public Ride createNewRide(RideRequest rideRequest, Driver driver) {
        rideRequest.setRideRequestStatus(RideRequestStatus.CONFIRMED);
        Ride ride = modelMapper.map(rideRequest , Ride.class);
        ride.setRideStatus(RideStatus.CONFIRMED);
        ride.setDriver(driver);
       // ride.setOtp(generateRandomOTP());
        ride.setId(null);
        rideRequestService.update(rideRequest);
        return  rideRepository.save(ride);
    }

    @Override
    public Ride updateRideStatus(Ride ride, RideStatus rideStatus)
    {
       ride.setRideStatus(rideStatus);
       return rideRepository.save(ride);
    }

    @Override
    public Page<Ride> getAllRidesOfRider(Rider rider, PageRequest pageRequest) {
        return rideRepository.findByRider(rider , pageRequest);
    }

    @Override
    public Page<Ride> getAllRidesOfDriver(Driver driver, PageRequest pageRequest) {
        return rideRepository.findByDriver(driver , pageRequest);
    }

}
