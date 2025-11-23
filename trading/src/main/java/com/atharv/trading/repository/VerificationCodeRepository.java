package com.atharv.trading.repository;

import com.atharv.trading.model.VerificationCode;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VerificationCodeRepository extends JpaRepository<VerificationCode,Long>
{

    public VerificationCode findByUserId(Long userId);


}
