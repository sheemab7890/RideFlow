package com.sheemab.project.uber.uberApp.strategies.impl;

import com.sheemab.project.uber.uberApp.entities.Driver;
import com.sheemab.project.uber.uberApp.entities.Payment;
import com.sheemab.project.uber.uberApp.entities.enums.PaymentStatus;
import com.sheemab.project.uber.uberApp.entities.enums.TransactionMethod;
import com.sheemab.project.uber.uberApp.repositories.PaymentRepository;
import com.sheemab.project.uber.uberApp.services.PaymentService;
import com.sheemab.project.uber.uberApp.services.WalletService;
import com.sheemab.project.uber.uberApp.strategies.PaymentStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

//Rider -> 100
//Driver ->70 Deduct 30Rs from Driver's wallet

@Service
@RequiredArgsConstructor
public class CashPaymentStrategy implements PaymentStrategy {

    private final WalletService walletService;
    private PaymentRepository paymentRepository;

    @Override
    public void processPayment(Payment payment) {
        Driver driver = payment.getRide().getDriver();  //Get the driver from payment

        double platfromCommisison = payment.getAmount() * PLATFORM_COMMISION;

        walletService.deductMoneyFromWallet(driver.getUser(), platfromCommisison ,null ,
                payment.getRide(), TransactionMethod.RIDE);

        payment.setPaymentStatus(PaymentStatus.CONFIRMED);
        paymentRepository.save(payment);
    }
}
