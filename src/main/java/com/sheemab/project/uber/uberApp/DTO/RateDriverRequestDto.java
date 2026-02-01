package com.sheemab.project.uber.uberApp.DTO;

import lombok.Data;

@Data
public class RateDriverRequestDto {
    private Long rideId;
    private Integer rating; // 1–5
}
