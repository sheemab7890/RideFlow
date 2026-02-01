package com.sheemab.project.uber.uberApp.controllers;

import com.sheemab.project.uber.uberApp.DTO.*;
import com.sheemab.project.uber.uberApp.advices.ApiResponse;
import com.sheemab.project.uber.uberApp.services.DriverService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/drivers")
@Secured("ROLE_DRIVER")
public class DriverController {

    private final DriverService driverService;

    @PostMapping(path = "/acceptRide/{rideRequestId}")
    public ResponseEntity<RideDto> acceptRide(@PathVariable Long rideRequestId){
        return ResponseEntity.ok(driverService.acceptRide(rideRequestId));
    }

    @PostMapping("/rides/{rideId}/arrived")
    public ResponseEntity<ApiResponse<String>> driverArrived(
            @PathVariable Long rideId) {

        driverService.driverArrived(rideId);

        return ResponseEntity.ok(new ApiResponse<>("OTP sent to rider"));
    }

    @PostMapping("/startRide/{rideRequestId}")
    public ResponseEntity<ApiResponse<RideDto>> startRide(
            @PathVariable Long rideRequestId,
            @RequestBody RideStartDto rideStartDto) {

        RideDto dto =
                driverService.startRide(rideRequestId, rideStartDto.getOtp());

        return ResponseEntity.ok(new ApiResponse<>(dto));
    }

    @PostMapping(path = "/endRide/{rideId}")
    public ResponseEntity<RideDto> endRide(@PathVariable Long rideId){
        return ResponseEntity.ok(driverService.endRide(rideId));
    }

    @GetMapping(path = "/getMyProfile")
    public ResponseEntity<DriverDto> getMyProfile(){
        return ResponseEntity.ok(driverService.getMyProfile());
    }

    @GetMapping(path = "/getMyRides")
    public ResponseEntity<Page<RideDto>> getAllMyRides(@RequestParam(defaultValue = "0")Integer pageOffset,
                                                       @RequestParam(defaultValue = "10", required = false) Integer pageSize){
        PageRequest pageRequest = PageRequest.of(pageOffset , pageSize,
                Sort.by(Sort.Direction.DESC, "createdTime" , "id"));
        return ResponseEntity.ok(driverService.getAllMyRides(pageRequest));
    }

}
