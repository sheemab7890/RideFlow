package com.sheemab.project.uber.uberApp.services.Impl;

import com.sheemab.project.uber.uberApp.DTO.DriverDto;
import com.sheemab.project.uber.uberApp.DTO.SignupDto;
import com.sheemab.project.uber.uberApp.DTO.UserDto;
import com.sheemab.project.uber.uberApp.Security.JWTService;
import com.sheemab.project.uber.uberApp.entities.Driver;
import com.sheemab.project.uber.uberApp.entities.User;
import com.sheemab.project.uber.uberApp.entities.enums.Role;
import com.sheemab.project.uber.uberApp.exception.ResourseNotFoundException;
import com.sheemab.project.uber.uberApp.exception.RunTimeConflictException;
import com.sheemab.project.uber.uberApp.repositories.UserRepository;
import com.sheemab.project.uber.uberApp.services.AuthService;
import com.sheemab.project.uber.uberApp.services.DriverService;
import com.sheemab.project.uber.uberApp.services.RiderService;
import com.sheemab.project.uber.uberApp.services.WalletService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final ModelMapper modelMapper;
    private final UserRepository userRepository;
    private final RiderService riderService;
    private final WalletService walletService;
    private  final DriverService driverService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JWTService jwtService;
    @Override
    public String[] login(String email, String password) {
        String tokens[]= new String[2];
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email , password)
        );
        User user = (User) authentication.getPrincipal();  //Get the user

        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        return new String[]{accessToken , refreshToken};
    }

    @Override
    @Transactional
    public UserDto signup(SignupDto signupDto) {
        User user = userRepository.findByEmail(signupDto.getEmail()).orElse(null);
        if(user !=null){
            throw new RunTimeConflictException("Cannot signup , User already exists with email" +signupDto.getEmail());
        }

        User mappedUser = modelMapper.map(signupDto , User.class);
        mappedUser.setRoles(Set.of(Role.RIDER));
        mappedUser.setPassword(passwordEncoder.encode(mappedUser.getPassword()));
        User savedUser = userRepository.save(mappedUser);

        //Create user related entities
      riderService.createNewRider(savedUser);
      walletService.createNewWallet(savedUser);

      return modelMapper.map(savedUser , UserDto.class);
    }

    @Override
    public DriverDto onboardNewDriver(Long userId , String vehicleId) {
       User user = userRepository.findById(userId)
               .orElseThrow(()-> new ResourseNotFoundException("User not found with id: "+userId));

       if(user.getRoles().contains(Role.DRIVER))
           throw new RunTimeConflictException("User with id "+userId +" is already a Driver");

       Driver createDriver = Driver.builder()
               .user(user)
               .ratingSum(0.0)
               .totalRatings(0)
               .vehicleId(vehicleId)
               .available(true)
               .build();
       user.getRoles().add(Role.DRIVER);  //Add Role to the user
       userRepository.save(user);
      Driver savedDriver = driverService.createNewDriver(createDriver);
      return modelMapper.map(savedDriver , DriverDto.class);
    }

    @Override
    public String refreshToken(String refreshToken) {
       Long userid = jwtService.getUserIdFromToken(refreshToken);
       User user = userRepository.findById(userid)
               .orElseThrow(()-> new ResourseNotFoundException("User not found with id: "+userid));
       return jwtService.generateAccessToken(user);
    }
}
