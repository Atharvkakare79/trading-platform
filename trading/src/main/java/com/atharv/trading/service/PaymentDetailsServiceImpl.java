package com.atharv.trading.service;

import com.atharv.trading.model.PaymentDetails;
import com.atharv.trading.model.User;
import com.atharv.trading.repository.PaymentDetailsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PaymentDetailsServiceImpl implements PaymentDetailsService{

    @Autowired
    private PaymentDetailsRepository paymentDetailsRepository;

    @Override
    public PaymentDetails addPaymentDetails(String accountNumber, String accountHolderName,
                                            String ifsc, String bankName, User user) {
                PaymentDetails paymentDetails=new PaymentDetails();

                paymentDetails.setAccountNumber(accountNumber);
                paymentDetails.setAccountHolderName(accountHolderName);
                paymentDetails.setIfsc(ifsc);
                paymentDetails.setBankName(bankName);
                paymentDetails.setUser(user);

                return paymentDetailsRepository.save(paymentDetails);
    }

    @Override
    public PaymentDetails getUsersPaymentDetails(User user) {
        return paymentDetailsRepository.findByUserId(user.getId());
    }
}
