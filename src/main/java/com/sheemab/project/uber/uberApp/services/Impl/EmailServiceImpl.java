package com.sheemab.project.uber.uberApp.services.Impl;

import com.sheemab.project.uber.uberApp.services.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    public void sendRideOtpEmail(String toEmail, String otp) {
       try{
           SimpleMailMessage message = new SimpleMailMessage();
           message.setTo(toEmail);
           message.setSubject("Your Ride OTP");
           message.setText(
                   "Your Ride OTP is: " + otp + "\n\n" +
                           "Please share this OTP with your driver to start the ride.\n" +
                           "This OTP is valid for 5 minutes."
           );

           mailSender.send(message);
       } catch (Exception e){
           log.info("Cannot send email, "+e.getMessage());
       }

    }
}
