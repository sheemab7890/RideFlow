package com.sheemab.project.uber.uberApp.services.Impl;

import com.sheemab.project.uber.uberApp.entities.User;
import com.sheemab.project.uber.uberApp.exception.ResourseNotFoundException;
import com.sheemab.project.uber.uberApp.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public final class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByEmail(username)
                .orElseThrow(() -> new ResourseNotFoundException("User with email " + username + " not found"));
    }


    public User getUserById(Long id){
        return userRepository.findById(id)
                .orElseThrow(()-> new ResourseNotFoundException("User not  found id: "+id));
    }

}
