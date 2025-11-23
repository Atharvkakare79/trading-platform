package com.atharv.trading.service;

import com.atharv.trading.domain.PaymentMethod;
import com.atharv.trading.model.PaymentOrder;
import com.atharv.trading.model.User;
import com.atharv.trading.response.PaymentResponse;
import com.razorpay.RazorpayException;
import com.stripe.exception.StripeException;
import org.springframework.security.access.method.P;

public interface PaymentService {

    PaymentOrder createOrder(User user, Long amount,
                             PaymentMethod paymentMethod);

    PaymentOrder getPaymentOrderById(Long id) throws Exception;

    Boolean ProceedPaymentOrder(PaymentOrder paymentOrder,String paymentId) throws RazorpayException;

    PaymentResponse createRazorpayPaymentLink(User user, Long amount);

    PaymentResponse createStripePaymentLink(User user,Long amount,Long orderId) throws StripeException;
}
