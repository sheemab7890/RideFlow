package com.sheemab.project.uber.uberApp.DTO;

import com.sheemab.project.uber.uberApp.entities.enums.PaymentMethod;
import com.sheemab.project.uber.uberApp.entities.enums.RideStatus;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class RideDto {
    private Long id;
    private PointDto pickupLocation;
    private PointDto dropOffLocation;

    private LocalDateTime createdTime;

    private RiderDto rider;

   // private String otp;

    private DriverDto driver;

    private PaymentMethod paymentMethod;

    private RideStatus rideStatus;

    private Double fare;

    private LocalDateTime startedAT;

    private LocalDateTime endedAt;
}
