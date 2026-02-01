package com.sheemab.project.uber.uberApp.consumer;

import com.sheemab.project.uber.uberApp.entities.Rider;
import com.sheemab.project.uber.uberApp.events.RiderRatingEvent;
import com.sheemab.project.uber.uberApp.exception.ResourseNotFoundException;
import com.sheemab.project.uber.uberApp.repositories.RiderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RiderRatingConsumer {

    private final RiderRepository repo;

    @KafkaListener(topics = "rider-rating-topic")
    public void consume(RiderRatingEvent event) {

        Rider rider = repo.findById(event.riderId())
                .orElseThrow(()-> new ResourseNotFoundException("Rider not found with id: "));

        rider.setRatingSum(rider.getRatingSum() + event.rating());
        rider.setTotalRatings(rider.getTotalRatings() + 1);

        repo.save(rider);
    }
}

