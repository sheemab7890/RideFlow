package com.sheemab.project.uber.uberApp.services.Impl;

import com.sheemab.project.uber.uberApp.DTO.DriverDto;
import com.sheemab.project.uber.uberApp.DTO.RideDto;
import com.sheemab.project.uber.uberApp.DTO.RiderDto;
import com.sheemab.project.uber.uberApp.DTO.UserDto;
import com.sheemab.project.uber.uberApp.entities.Driver;
import com.sheemab.project.uber.uberApp.entities.Ride;
import com.sheemab.project.uber.uberApp.entities.RideRequest;
import com.sheemab.project.uber.uberApp.entities.User;
import com.sheemab.project.uber.uberApp.entities.enums.RideRequestStatus;
import com.sheemab.project.uber.uberApp.entities.enums.RideStatus;
import com.sheemab.project.uber.uberApp.exception.ResourseNotFoundException;
import com.sheemab.project.uber.uberApp.repositories.DriverRepository;
import com.sheemab.project.uber.uberApp.services.*;
import com.sheemab.project.uber.uberApp.utils.OtpUtil;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;


@Service
@RequiredArgsConstructor
public class DriverServiceImpl implements DriverService {

 private final RideRequestService rideRequestService;
 private final DriverRepository driverRepository;
 private final RideService rideService;
 private final  ModelMapper modelMapper;
 private final PaymentService paymentService;
 private final EmailService emailService;
 private final RedisTemplate<String, String> redisTemplate;

    @Override
    @Transactional
    public RideDto acceptRide(Long rideRequestId) {
        RideRequest rideRequest = rideRequestService.findRideRequestById(rideRequestId);

        if(!rideRequest.getRideRequestStatus().equals(RideRequestStatus.PENDING)) {
            throw new RuntimeException("RideRequest cannot be accepted, status is "+ rideRequest.getRideRequestStatus());
        }

        Driver currentDriver = getCurrentDriver();
        if(!currentDriver.getAvailable()) {
            throw new RuntimeException("Driver cannot accept ride due to unavailability");
        }
       Driver savedDriver = updateDriverAvailablity(currentDriver ,false);
        Ride ride = rideService.createNewRide(rideRequest, savedDriver);

        return modelMapper.map(ride, RideDto.class);

    }

    @Override
    public void driverArrived(Long rideId) {
        Ride ride = rideService.getRideById(rideId);
        Driver driver = getCurrentDriver();

        if(!driver.equals(ride.getDriver())){
            throw new RuntimeException("Driver Cannot start a ride as he has not accepted it earlier");
        }

        if (!ride.getRideStatus().equals(RideStatus.CONFIRMED)) {
            throw new RuntimeException("Ride not in CONFIRMED state");
        }

        // 1️⃣ Generate OTP
        String otp = OtpUtil.generateOtp();

        // 2️⃣ Store OTP in Redis (5 min)
        String key = "RIDE_OTP:" + rideId;
        redisTemplate.opsForValue()
                .set(key, otp, Duration.ofMinutes(5));

        String email = ride.getRider().getUser().getEmail();

        emailService.sendRideOtpEmail(email, otp);  // EMAIL

        rideService.updateRideStatus(ride, RideStatus.OTP_SENT);

    }

    @Override
    public RideDto cancelRide(Long rideId) {
       Ride ride = rideService.getRideById(rideId);

        Driver driver = getCurrentDriver();
        if(!driver.equals(ride.getDriver())){
            throw new RuntimeException("Driver Cannot start a ride as he has not accepted it earlier");
        }

        if(!ride.getRideStatus().equals(RideStatus.CONFIRMED)){
            throw  new RuntimeException("Ride cannot be cancelled, invalid status: "+ride.getRideStatus());
        }

        rideService.updateRideStatus(ride , RideStatus.CANCELLED);
        updateDriverAvailablity(driver , true);
        return modelMapper.map(ride , RideDto.class);

    }

    @Override
    public RideDto startRide(Long rideId , String otp ) {

      Ride ride = rideService.getRideById(rideId);
      Driver driver = getCurrentDriver();

      if(!driver.equals(ride.getDriver())){
          throw new RuntimeException("Driver Cannot start a ride as he has not accepted it earlier");
      }

        if (!ride.getRideStatus()
                .equals(RideStatus.OTP_SENT)) {
            throw new RuntimeException(
                    "OTP not sent yet"
            );
        }

        String key = "RIDE_OTP:" + rideId;
        String savedOtp =
                redisTemplate.opsForValue().get(key);

        if (savedOtp == null) {
            throw new RuntimeException("OTP expired");
        }

        if (!savedOtp.equals(otp)) {
            throw new RuntimeException("Invalid OTP:"+otp);
        }

        // OTP one-time use
        redisTemplate.delete(key);

      ride.setStartedAT(LocalDateTime.now());
    Ride savedRide = rideService.updateRideStatus(ride , RideStatus.ONGOING);

    paymentService.createNewPayment(savedRide);
   // ratingService.createNewRating(savedRide);

      return modelMapper.map(savedRide , RideDto.class);
    }

    @Override
    @Transactional
    public RideDto endRide(Long rideId) {
        Ride ride = rideService.getRideById(rideId);
        Driver driver = getCurrentDriver();
        if(!driver.equals(ride.getDriver())){
            throw new RuntimeException("Driver Cannot start a ride as he has not accepted it earlier");
        }
        if(!ride.getRideStatus().equals(RideStatus.ONGOING)){
            throw new RuntimeException("Ride status is not ONGOING hence cannot be ended, status: "+ride.getRideStatus());
        }
        ride.setEndedAt(LocalDateTime.now());
       Ride savedRide = rideService.updateRideStatus(ride , RideStatus.ENDED);
        updateDriverAvailablity(driver , true);

        paymentService.processPayment(ride);

      return modelMapper.map(savedRide , RideDto.class);
    }

    @Override
    public DriverDto getMyProfile() {
        Driver currentDriver = getCurrentDriver();

        DriverDto driverDto = new DriverDto();
        driverDto.setId(currentDriver.getId());
        driverDto.setAvailable(currentDriver.getAvailable());
        driverDto.setVehicleId(currentDriver.getVehicleId());
        driverDto.setRating(
                BigDecimal.valueOf(currentDriver.getAverageRating())
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue()
        );
        driverDto.setUser(modelMapper.map(currentDriver.getUser(), UserDto.class));

        return driverDto;
    }

    @Override
    public Page<RideDto> getAllMyRides(PageRequest pageRequest) {
        Driver currentDriver = getCurrentDriver();
        return rideService.getAllRidesOfDriver(currentDriver , pageRequest).map(
                ride -> modelMapper.map(ride , RideDto.class)
        );
    }


    @Override
    public Driver getCurrentDriver() {
      User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
     return driverRepository.findByUser(user)
                .orElseThrow(()-> new ResourseNotFoundException("Driver not associated with user with id "+user.getId()));
    }

    @Override
    public Driver updateDriverAvailablity(Driver driver, boolean available) {
        driver.setAvailable(available);
       return driverRepository.save(driver);
    }

    @Override
    public Driver createNewDriver(Driver driver) {
       return driverRepository.save(driver);
    }
}
