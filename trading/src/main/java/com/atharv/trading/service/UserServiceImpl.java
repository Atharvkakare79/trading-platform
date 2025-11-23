package com.atharv.trading.service;

import com.atharv.trading.config.JwtProvider;
import com.atharv.trading.domain.VerificationType;
import com.atharv.trading.model.TwoFactorAuth;
import com.atharv.trading.model.User;
import com.atharv.trading.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public User findUserProfileByJwt(String jwt) throws Exception {
        String email = JwtProvider.getEmailFromToken(jwt);
        User user = userRepository.findByEmail(email);

        if (user == null) {
            throw new Exception("User not found");
        }
        return user;
    }

    @Override
    public User findUserByEmail(String email) throws Exception {
        User user = userRepository.findByEmail(email);

        if (user == null) {
            throw new Exception("User not found");
        }
        return user;
    }

    @Override
    public User findUserById(Long userId) throws Exception {
        Optional<User> user = userRepository.findById(userId);
        if (user.isEmpty()) {
            throw new Exception("User not found");
        }
        return user.get();
    }

    // ✅ Main version using enum
    @Override
    public User enableTwoFactorAuthentication(VerificationType verificationType, String sendTo, User user) {
        TwoFactorAuth twoFactorAuth = new TwoFactorAuth();
        twoFactorAuth.setEnabled(true);
        twoFactorAuth.setSendTo(sendTo);
        twoFactorAuth.setVerificationType(verificationType);

        user.setTwoFactorAuth(twoFactorAuth);
        return userRepository.save(user);
    }

    // ✅ Overloaded version using String — prevents compile error & supports existing calls
    @Override
    public User enableTwoFactorAuthentication(String verificationType, String sendTo, User user) {
        VerificationType typeEnum = VerificationType.fromString(verificationType);
        if (typeEnum == null) {
            throw new IllegalArgumentException("Invalid verification type: " + verificationType);
        }
        return enableTwoFactorAuthentication(typeEnum, sendTo, user);
    }

    @Override
    public User updatePassword(User user, String newPassword) {
        user.setPassword(newPassword);
        return userRepository.save(user);
    }
}
