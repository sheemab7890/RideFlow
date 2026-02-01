package com.sheemab.project.uber.uberApp.repositories;

import com.sheemab.project.uber.uberApp.entities.Driver;
import com.sheemab.project.uber.uberApp.entities.Rating;
import com.sheemab.project.uber.uberApp.entities.Ride;
import com.sheemab.project.uber.uberApp.entities.Rider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RatingRepository extends JpaRepository<Rating, Long> {
    List<Rating> findByRider(Rider rider);
    List<Rating> findByDriver(Driver driver);
    boolean existsByRideId(Long rideId);

    Optional<Rating> findByRide(Ride ride);
}
