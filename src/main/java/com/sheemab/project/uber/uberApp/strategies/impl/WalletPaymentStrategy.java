package com.sheemab.project.uber.uberApp.strategies.impl;

import com.sheemab.project.uber.uberApp.entities.Driver;
import com.sheemab.project.uber.uberApp.entities.Payment;
import com.sheemab.project.uber.uberApp.entities.Rider;
import com.sheemab.project.uber.uberApp.entities.enums.PaymentStatus;
import com.sheemab.project.uber.uberApp.entities.enums.TransactionMethod;
import com.sheemab.project.uber.uberApp.repositories.PaymentRepository;
import com.sheemab.project.uber.uberApp.services.PaymentService;
import com.sheemab.project.uber.uberApp.services.WalletService;
import com.sheemab.project.uber.uberApp.strategies.PaymentStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

//Rider had 232 , Driver had 500
//Ride cost is 100, commission =30
//Rider -> 232-100 = 132
//Driver -> 500 + (100-300) = 570

@Service
@RequiredArgsConstructor
public class WalletPaymentStrategy implements PaymentStrategy {

    private final WalletService walletService;
    private  final PaymentRepository paymentRepository;

    @Override
    @Transactional
    public void processPayment(Payment payment) {
      Driver driver = payment.getRide().getDriver();
      Rider rider = payment.getRide().getRider();
      walletService.deductMoneyFromWallet(rider.getUser(), payment.getAmount(),
              null, payment.getRide(), TransactionMethod.RIDE);

      double driverRemainingMoney = payment.getAmount() * (1 - PLATFORM_COMMISION);

      walletService.addMoneyToWallet(driver.getUser(), driverRemainingMoney, null,
              payment.getRide(), TransactionMethod.RIDE);

      payment.setPaymentStatus(PaymentStatus.CONFIRMED);
      paymentRepository.save(payment);
    }
}
