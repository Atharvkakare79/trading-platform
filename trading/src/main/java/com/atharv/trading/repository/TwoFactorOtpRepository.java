package com.atharv.trading.repository;

import com.atharv.trading.model.TwoFactorOTP;
import com.atharv.trading.service.TwoFactorOtpService;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TwoFactorOtpRepository extends JpaRepository<TwoFactorOTP,String>{

    TwoFactorOTP findByUserId(Long userId);
}
