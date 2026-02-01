package com.sheemab.project.uber.uberApp.utils;

import java.util.Random;

public class OtpUtil {

    public static String generateOtp() {
        return String.valueOf(
                1000 + new Random().nextInt(9000)
        );
    }
}
