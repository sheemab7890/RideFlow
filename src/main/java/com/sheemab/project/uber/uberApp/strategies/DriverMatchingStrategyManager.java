package com.sheemab.project.uber.uberApp.strategies;


import com.sheemab.project.uber.uberApp.strategies.impl.DriverMatchingHighestRatedDriverStrategy;
import com.sheemab.project.uber.uberApp.strategies.impl.DriverMatchingNearestDriverStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;



@RequiredArgsConstructor
@Component
public class DriverMatchingStrategyManager {

    private final DriverMatchingHighestRatedDriverStrategy highestRatedDriverStrategy;
    private final DriverMatchingNearestDriverStrategy nearestDriverStrategy;

    public DriverMatchingStrategy driverMatchingStrategy(double riderRating){
        if(riderRating > 4.8){
            return highestRatedDriverStrategy;
        }
        else{
            return nearestDriverStrategy;
        }
    }
}
