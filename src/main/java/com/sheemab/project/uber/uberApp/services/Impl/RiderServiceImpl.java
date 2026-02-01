package com.sheemab.project.uber.uberApp.services.Impl;

import com.sheemab.project.uber.uberApp.DTO.*;
import com.sheemab.project.uber.uberApp.entities.*;
import com.sheemab.project.uber.uberApp.entities.enums.RideRequestStatus;
import com.sheemab.project.uber.uberApp.entities.enums.RideStatus;
import com.sheemab.project.uber.uberApp.exception.ResourseNotFoundException;
import com.sheemab.project.uber.uberApp.repositories.RideRequestRepository;
import com.sheemab.project.uber.uberApp.repositories.RiderRepository;
import com.sheemab.project.uber.uberApp.services.DriverService;
import com.sheemab.project.uber.uberApp.services.RideService;
import com.sheemab.project.uber.uberApp.services.RiderService;
import com.sheemab.project.uber.uberApp.strategies.DriverMatchingStrategyManager;
import com.sheemab.project.uber.uberApp.strategies.RideFareStrategyManager;
import lombok.RequiredArgsConstructor;
import org.locationtech.jts.geom.Point;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class RiderServiceImpl implements RiderService {

    private final ModelMapper modelMapper;
    private final DriverMatchingStrategyManager driverMatchingStrategyManager;
    private final RideFareStrategyManager fareStrategyManager;
    private final RideRequestRepository rideRequestRepository;
    private final RiderRepository riderRepository;
    private final RideService rideService;
    private final DriverService driverService;
    private final DistanceServiceOSRMImpl distanceServiceOSRM;

    @Override
    @Transactional
    public RideRequestDto requestRide(RideRequestDto rideRequestDto) {

        Rider rider = getCurrentRider();
        RideRequest rideRequest = modelMapper.map(rideRequestDto , RideRequest.class);

       rideRequest.setRideRequestStatus(RideRequestStatus.PENDING);
       rideRequest.setRider(rider);

       Double fare = fareStrategyManager.calculateFare(rideRequest);
       rideRequest.setFare(fare);

       RideRequest savedRideRequest = rideRequestRepository.save(rideRequest);

       driverMatchingStrategyManager.driverMatchingStrategy(rider.getAverageRating()).findMatchingDriver(rideRequest);
        return modelMapper.map(savedRideRequest , RideRequestDto.class);
    }

    @Override
    public RideDto cancelRide(Long rideId) {
        Rider rider = getCurrentRider();
        Ride ride = rideService.getRideById(rideId);

     if(!rider.equals(ride.getRider())){
         throw new RuntimeException("Rider does not own this ride with id: "+rideId);
     }

        if(!ride.getRideStatus().equals(RideStatus.CONFIRMED)){
            throw  new RuntimeException("Ride cannot be cancelled, invalid status: "+ride.getRideStatus());
        }

       Ride savedRide = rideService.updateRideStatus(ride , RideStatus.CANCELLED);
        driverService.updateDriverAvailablity(ride.getDriver() , true);
        return modelMapper.map(savedRide , RideDto.class);
    }

    @Override
    public RiderDto getMyProfile() {
       Rider currentRider = getCurrentRider();

       RiderDto riderDto = new RiderDto();
       riderDto.setId(currentRider.getId());
       riderDto.setUser(modelMapper.map(currentRider.getUser(), UserDto.class));
       riderDto.setRating(
               BigDecimal.valueOf(currentRider.getAverageRating())
                       .setScale(2, RoundingMode.HALF_UP)
                       .doubleValue()
       );

       return riderDto;
    }

    @Override
    public Page<RideDto> getAllMyRides(PageRequest pageRequest) {
       Rider currentRider = getCurrentRider();
       return rideService.getAllRidesOfRider(currentRider, pageRequest).map(
               ride -> modelMapper.map(ride , RideDto.class)
       );
    }

    @Override
    public Rider createNewRider(User user) {
        Rider rider = Rider
                .builder()
                .user(user)
                .build();
        return riderRepository.save(rider);
    }

    @Override
    public Rider getCurrentRider() {
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return riderRepository.findByUser(user).orElseThrow(()-> new ResourseNotFoundException(
                "Rider not associated with user with id: "+user.getId()));
    }
}
