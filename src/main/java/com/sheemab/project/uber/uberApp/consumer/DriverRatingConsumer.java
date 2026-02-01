package com.sheemab.project.uber.uberApp.consumer;

import com.sheemab.project.uber.uberApp.entities.Driver;
import com.sheemab.project.uber.uberApp.events.DriverRatingEvent;
import com.sheemab.project.uber.uberApp.exception.ResourseNotFoundException;
import com.sheemab.project.uber.uberApp.repositories.DriverRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DriverRatingConsumer {

    private final DriverRepository repo;

    @KafkaListener(topics = "driver-rating-topic")
    public void consume(DriverRatingEvent event) {

        Driver driver = repo.findById(event.driverId())
                .orElseThrow(()-> new ResourseNotFoundException("Driver not found with id: "+event.driverId()));

        driver.setRatingSum(driver.getRatingSum() + event.rating());
        driver.setTotalRatings(driver.getTotalRatings() + 1);

        repo.save(driver);
    }
}

