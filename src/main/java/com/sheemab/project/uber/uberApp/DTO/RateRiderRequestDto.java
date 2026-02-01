package com.sheemab.project.uber.uberApp.DTO;

import lombok.Data;

@Data
public class RateRiderRequestDto {
    private Long rideId;
    private Integer rating; // 1–5
}
