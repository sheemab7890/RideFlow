package com.sheemab.project.uber.uberApp.services.Impl;

import com.sheemab.project.uber.uberApp.entities.RideRequest;
import com.sheemab.project.uber.uberApp.exception.ResourseNotFoundException;
import com.sheemab.project.uber.uberApp.repositories.RideRequestRepository;
import com.sheemab.project.uber.uberApp.services.RideRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RideRequestServiceImpl implements RideRequestService {

    private final RideRequestRepository rideRequestRepository;

    @Override
    public RideRequest findRideRequestById(Long rideRequestId) {
        return rideRequestRepository.findById(rideRequestId)
                .orElseThrow(()-> new ResourseNotFoundException("RideRequest not Found with id: " +rideRequestId));
    }

    @Override
    public void update(RideRequest rideRequest) {
       rideRequestRepository.findById(rideRequest.getId())
               .orElseThrow(()-> new ResourseNotFoundException("RideRequest not found with id; "+rideRequest.getId()));
       rideRequestRepository.save(rideRequest);
    }
}
