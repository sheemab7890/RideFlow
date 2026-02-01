package com.sheemab.project.uber.uberApp.services;

import com.sheemab.project.uber.uberApp.DTO.RateDriverRequestDto;
import com.sheemab.project.uber.uberApp.DTO.RateRiderRequestDto;

public interface RatingService {

    void rateDriver(RateDriverRequestDto req);

    void rateRider(RateRiderRequestDto req);
}

