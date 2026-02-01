package com.sheemab.project.uber.uberApp.services.Impl;

import com.sheemab.project.uber.uberApp.DTO.RateDriverRequestDto;
import com.sheemab.project.uber.uberApp.DTO.RateRiderRequestDto;
import com.sheemab.project.uber.uberApp.entities.Driver;
import com.sheemab.project.uber.uberApp.entities.Rating;
import com.sheemab.project.uber.uberApp.entities.Ride;
import com.sheemab.project.uber.uberApp.entities.Rider;
import com.sheemab.project.uber.uberApp.entities.enums.RideStatus;
import com.sheemab.project.uber.uberApp.events.DriverRatingEvent;
import com.sheemab.project.uber.uberApp.events.RiderRatingEvent;
import com.sheemab.project.uber.uberApp.repositories.RatingRepository;
import com.sheemab.project.uber.uberApp.repositories.RideRepository;
import com.sheemab.project.uber.uberApp.services.RatingService;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;


@Service
@RequiredArgsConstructor
public class RatingServiceImpl implements RatingService {

    private final RatingRepository ratingRepo;
    private final RideRepository rideRepo;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Transactional
    public void rateDriver(RateDriverRequestDto req) {

        Ride ride = rideRepo.findById(req.getRideId())
                .orElseThrow();

        if (!ride.getRideStatus().equals(RideStatus.ENDED))
            throw new RuntimeException("Ride not completed");

        Rating rating = ratingRepo.findByRide(ride)
                .orElse(new Rating());

        boolean alreadyRated = ratingRepo.existsByRideId(req.getRideId());
        if(alreadyRated) throw new RuntimeException("Cannot rate the same ride again");

        Driver driver = ride.getDriver();

        rating.setRide(ride);
        rating.setDriver(ride.getDriver());
        rating.setRider(ride.getRider());

        rating.setDriverRating(
                BigDecimal.valueOf(driver.getAverageRating())
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue()); //set driver Average Rating

        ratingRepo.save(rating);

        //  Kafka event
        kafkaTemplate.send(
                "driver-rating-topic",
                new DriverRatingEvent(
                        ride.getDriver().getId(),
                        req.getRating()
                )
        );
    }


    @Transactional
    public void rateRider(RateRiderRequestDto req) {

        Ride ride = rideRepo.findById(req.getRideId())
                .orElseThrow();

        if (!ride.getRideStatus().equals(RideStatus.ENDED))
            throw new RuntimeException("Ride not completed");

        Rating rating = ratingRepo.findByRide(ride)
                .orElse(new Rating());

        Rider rider = ride.getRider();

        rating.setRide(ride);
        rating.setDriver(ride.getDriver());
        rating.setRider(ride.getRider());
        rating.setRiderRating(
                BigDecimal.valueOf(rider.getAverageRating())
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue()); // set rider average rating

        ratingRepo.save(rating);

        //  Kafka event
        kafkaTemplate.send(
                "rider-rating-topic",
                new RiderRatingEvent(
                        ride.getRider().getId(),
                        req.getRating()
                )
        );
    }

}

