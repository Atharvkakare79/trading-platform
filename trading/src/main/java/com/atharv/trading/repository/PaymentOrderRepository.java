package com.atharv.trading.repository;

import com.atharv.trading.model.PaymentOrder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentOrderRepository  extends JpaRepository<PaymentOrder,Long> {
}
