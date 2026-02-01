package com.sheemab.project.uber.uberApp.events;

public record RiderRatingEvent(
        Long riderId,
        Integer rating
) {}

