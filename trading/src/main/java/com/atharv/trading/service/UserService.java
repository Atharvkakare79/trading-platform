package com.atharv.trading.service;

import com.atharv.trading.domain.VerificationType;
import com.atharv.trading.model.User;

public interface UserService {

        User findUserProfileByJwt(String jwt) throws Exception;

        User findUserByEmail(String email) throws Exception;

        User findUserById(Long userId) throws Exception;

        // existing
        User enableTwoFactorAuthentication(VerificationType verificationType, String sendTo, User user);

        // ✅ ADD this overloaded method (this removes your error)
        User enableTwoFactorAuthentication(String verificationType, String sendTo, User user);

        User updatePassword(User user, String newPassword);
}
