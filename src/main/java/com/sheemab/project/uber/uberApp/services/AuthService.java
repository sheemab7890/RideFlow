package com.sheemab.project.uber.uberApp.services;

import com.sheemab.project.uber.uberApp.DTO.DriverDto;
import com.sheemab.project.uber.uberApp.DTO.SignupDto;
import com.sheemab.project.uber.uberApp.DTO.UserDto;

public interface AuthService {
    String[]  login(String email, String password);

    UserDto signup(SignupDto signupDto);

    DriverDto onboardNewDriver(Long userId , String vehicleId);

    String refreshToken(String refreshToken);
}
