package com.sheemab.project.uber.uberApp.strategies;

import com.sheemab.project.uber.uberApp.entities.RideRequest;
import com.sheemab.project.uber.uberApp.strategies.impl.RidefareSurgePricingFareCalculationStrategy;
import com.sheemab.project.uber.uberApp.strategies.impl.RiderFareDefaultFareCalculationStrategy;
import com.sheemab.project.uber.uberApp.strategies.modifier.FareModifier;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalTime;
import java.util.List;

@RequiredArgsConstructor
@Component
public class RideFareStrategyManager {

    private final RiderFareDefaultFareCalculationStrategy defaultStrategy;
    private final RidefareSurgePricingFareCalculationStrategy surgeStrategy;
    private final List<FareModifier> fareModifiers;

    public double calculateFare(RideRequest rideRequest) {

        // 1️⃣ Decide base strategy (SURGE or DEFAULT)
        boolean isSurge =
                LocalTime.now().isAfter(LocalTime.of(18, 0)) &&
                        LocalTime.now().isBefore(LocalTime.of(21, 0));

        double fare = isSurge
                ? surgeStrategy.calculateFare(rideRequest)
                : defaultStrategy.calculateFare(rideRequest);

        // 2️⃣ Apply all modifiers (RAIN, future NIGHT, etc.)
        for (FareModifier modifier : fareModifiers) {
            fare = modifier.apply(fare, rideRequest);
        }

        return BigDecimal.valueOf(fare)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }
}
