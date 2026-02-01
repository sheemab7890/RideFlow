package com.sheemab.project.uber.uberApp.services;

import com.sheemab.project.uber.uberApp.entities.Payment;
import com.sheemab.project.uber.uberApp.entities.Ride;
import com.sheemab.project.uber.uberApp.entities.enums.PaymentStatus;

public interface PaymentService {
    void processPayment(Ride ride);

    Payment createNewPayment(Ride ride);

    void updatePaymentService(Payment payment , PaymentStatus paymentStatus);
}
