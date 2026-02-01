package com.sheemab.project.uber.uberApp.services;

import org.locationtech.jts.geom.Point;

public interface WeatherService {
    boolean isRaining(Point pickupPoint);
}
