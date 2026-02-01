package com.sheemab.project.uber.uberApp.events;

public record DriverRatingEvent(
        Long driverId,
        Integer rating
) {}

