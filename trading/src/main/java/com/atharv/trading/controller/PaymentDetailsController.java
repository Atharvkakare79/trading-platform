package com.atharv.trading.controller;

import com.atharv.trading.model.PaymentDetails;
import com.atharv.trading.model.User;
import com.atharv.trading.service.PaymentDetailsService;
import com.atharv.trading.service.UserService;
import jdk.jshell.spi.ExecutionControl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class PaymentDetailsController {
    @Autowired
    private UserService userService;

    @Autowired
    private PaymentDetailsService paymentDetailsService;

    public ResponseEntity<PaymentDetails>addPaymentDetails(
            @RequestBody PaymentDetails paymentDetailsRequest,
            @RequestHeader("Authorization")String jwt) throws Exception {

            User user=userService.findUserProfileByJwt(jwt);

        PaymentDetails paymentDetails=paymentDetailsService.addPaymentDetails(
                paymentDetailsRequest.getAccountNumber(),
                paymentDetailsRequest.getAccountNumber(),
                paymentDetailsRequest.getIfsc(),
                paymentDetailsRequest.getBankName(),
                user
        );
        return new ResponseEntity<>(paymentDetails, HttpStatus.CREATED);
    }


    public ResponseEntity<PaymentDetails>getUserPaymentDetails(
            @RequestHeader("Authorization")String jwt) throws Exception {

            User user=userService.findUserProfileByJwt(jwt);

            PaymentDetails paymentDetails=paymentDetailsService.getUsersPaymentDetails(user);
            return new ResponseEntity<>(paymentDetails,HttpStatus.CREATED);
    }


}
