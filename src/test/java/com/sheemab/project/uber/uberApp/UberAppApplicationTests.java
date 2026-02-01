package com.sheemab.project.uber.uberApp;

import com.sheemab.project.uber.uberApp.services.EmailService;
import com.sheemab.project.uber.uberApp.utils.OtpUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootTest
class UberAppApplicationTests {

	@Autowired
	private EmailService emailService;

	@Autowired
	PasswordEncoder passwordEncoder;

	@Test
	void contextLoads() {
		emailService.sendRideOtpEmail("sheemabraza42@gmail.com","12345");
	}

	@Test
	void generateBcrypt(){
		String hash = passwordEncoder.encode("passwordFiona123");
		System.out.println(hash);
	}

}
