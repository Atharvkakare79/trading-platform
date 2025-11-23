package com.atharv.trading.service;

import com.atharv.trading.domain.VerificationType;
import com.atharv.trading.model.User;
import com.atharv.trading.model.VerificationCode;

public interface VerificationCodeService {

    VerificationCode sendVerificationCode(User user, VerificationType verificationtype);

    VerificationCode getVerificationCodeById(Long id) throws Exception;

    VerificationCode getVerificationCodeByUser(Long userId);



    void deleteVerificationCodeById(VerificationCode verificationCode);
}
