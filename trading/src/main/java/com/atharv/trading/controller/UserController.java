package com.atharv.trading.controller;

import com.atharv.trading.domain.VerificationType;
import com.atharv.trading.model.ForgotPasswordToken;
import com.atharv.trading.model.User;
import com.atharv.trading.model.VerificationCode;
import com.atharv.trading.request.ForgotPasswordTokenRequest;
import com.atharv.trading.request.ResetPasswordRequest;
import com.atharv.trading.response.ApiResponse;
import com.atharv.trading.response.AuthResponse;
import com.atharv.trading.service.EmailService;
import com.atharv.trading.service.ForgotPasswordService;
import com.atharv.trading.service.UserService;
import com.atharv.trading.service.VerificationCodeService;
import com.atharv.trading.utils.OtpUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private VerificationCodeService verificationCodeService;

    @Autowired
    private ForgotPasswordService forgotPasswordService;

    @Autowired
    private EmailService emailService;

    // -------------------------------
    // ✅ Get User Profile
    // -------------------------------
    @GetMapping("/api/users")
    public ResponseEntity<User> getUserProfile(@RequestHeader("Authorization") String jwt) throws Exception {
        User user = userService.findUserProfileByJwt(jwt);
        return new ResponseEntity<>(user, HttpStatus.OK);
    }

    // -------------------------------
    // ✅ Send OTP for Two-Factor Verification
    // -------------------------------
    @PostMapping("/api/users/verification/{verificationType}/send-otp")
    public ResponseEntity<String> sendVerificationOtp(@RequestHeader("Authorization") String jwt,
                                                      @PathVariable VerificationType verificationType) throws Exception {

        User user = userService.findUserProfileByJwt(jwt);

        VerificationCode verificationCode = verificationCodeService.getVerificationCodeByUser(user.getId());
        if (verificationCode == null) {
            verificationCode = verificationCodeService.sendVerificationCode(user, verificationType);
        }

        if (verificationType.equals(VerificationType.EMAIL)) {
            emailService.sendVerificationOtpEmail(user.getEmail(), verificationCode.getOtp());
        }

        return new ResponseEntity<>("Verification OTP sent successfully", HttpStatus.OK);
    }

    // -------------------------------
    // ✅ Verify OTP for Enabling Two-Factor Authentication
    // -------------------------------
    @PatchMapping("/api/users/enable-two-factor/verify-otp/{otp}")
    public ResponseEntity<User> enableTwoFactorAuthentication(@PathVariable String otp,
                                                              @RequestHeader("Authorization") String jwt) throws Exception {
        User user = userService.findUserProfileByJwt(jwt);
        VerificationCode verificationCode = verificationCodeService.getVerificationCodeByUser(user.getId());

        boolean isVerified = verificationCode.getOtp().equals(otp);
        if (isVerified) {
            String sendTo = verificationCode.getVerificationType().equals(VerificationType.EMAIL)
                    ? verificationCode.getEmail()
                    : verificationCode.getMobile();

            userService.enableTwoFactorAuthentication(
                    verificationCode.getVerificationType(), sendTo, user);

            verificationCodeService.deleteVerificationCodeById(verificationCode);
            return new ResponseEntity<>(user, HttpStatus.OK);
        }

        throw new Exception("Wrong OTP");
    }

    // -------------------------------
    // ✅ Send OTP for Forgot Password
    // -------------------------------
    @PostMapping("/auth/users/forgot-password/send-otp")
    public ResponseEntity<AuthResponse> sendForgotPasswordOtp(@RequestBody ForgotPasswordTokenRequest req) throws Exception {
        User user = userService.findUserByEmail(req.getSendTo());
        String otp = OtpUtils.generateOTP();
        String id = UUID.randomUUID().toString();

        // Check if token already exists for the user
        ForgotPasswordToken token = forgotPasswordService.findByUser(user.getId());

        if (token == null) {
            token = forgotPasswordService.createToken(user, id, otp, req.getVerificationType(), req.getSendTo());
        } else {
            token.setOtp(otp);
        }

        forgotPasswordService.createToken(user, token.getId(), token.getOtp(), req.getVerificationType(), req.getSendTo());

        if (req.getVerificationType().equals(VerificationType.EMAIL)) {
            emailService.sendVerificationOtpEmail(user.getEmail(), token.getOtp());
        }

        AuthResponse response = new AuthResponse();
        response.setSession(token.getId());
        response.setMessage("Password reset OTP sent successfully");

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // -------------------------------
    // ✅ Reset Password (Verify OTP)
    // -------------------------------
    @PatchMapping("/auth/users/reset-password/verify-otp")
    public ResponseEntity<ApiResponse> resetPassword(@RequestParam String id,
                                                     @RequestBody ResetPasswordRequest req) throws Exception {

        ForgotPasswordToken forgotPasswordToken = forgotPasswordService.findById(id);

        if (forgotPasswordToken == null) {
            throw new Exception("Invalid session ID");
        }

        boolean isVerified = forgotPasswordToken.getOtp().equals(req.getOtp());

        if (isVerified) {
            userService.updatePassword(forgotPasswordToken.getUser(), req.getPassword());
            forgotPasswordService.deleteToken(forgotPasswordToken);

            ApiResponse res = new ApiResponse();
            res.setMessage("Password updated successfully");
            return new ResponseEntity<>(res, HttpStatus.ACCEPTED);
        }

        throw new Exception("Wrong OTP");
    }
}
