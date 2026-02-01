package com.sheemab.project.uber.uberApp.controllers;

import com.sheemab.project.uber.uberApp.DTO.RateDriverRequestDto;
import com.sheemab.project.uber.uberApp.DTO.RateRiderRequestDto;
import com.sheemab.project.uber.uberApp.services.RatingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/ratings")
public class RatingController {

    private final RatingService service;

    // Rider → Driver
    @PostMapping("/driver")
    public ResponseEntity<?> rateDriver(@RequestBody RateDriverRequestDto req) {
        service.rateDriver(req);
        return ResponseEntity.ok("Driver rated");
    }

    // Driver → Rider
    @PostMapping("/rider")
    public ResponseEntity<?> rateRider(@RequestBody RateRiderRequestDto req) {
        service.rateRider(req);
        return ResponseEntity.ok("Rider rated");
    }
}

