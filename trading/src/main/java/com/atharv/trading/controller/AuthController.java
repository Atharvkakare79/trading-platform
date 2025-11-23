package com.atharv.trading.controller;

import com.atharv.trading.config.JwtProvider;
import com.atharv.trading.model.TwoFactorOTP;
import com.atharv.trading.model.User;
import com.atharv.trading.repository.UserRepository;
import com.atharv.trading.response.AuthResponse;
import com.atharv.trading.service.CustomUserDetailService;
import com.atharv.trading.service.EmailService;
import com.atharv.trading.service.TwoFactorOtpService;
import com.atharv.trading.utils.OtpUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

     @Autowired
    private CustomUserDetailService customUserDetailService;

     @Autowired
     private TwoFactorOtpService twoFactorOtpService;

     @Autowired
     private EmailService emailService;

    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> register(@RequestBody User user) {

        User isEmailExist = userRepository.findByEmail(user.getEmail());

        if (isEmailExist != null) {
            throw new RuntimeException("email is already used with another account");
        }

        User newUser = new User();
        newUser.setEmail(user.getEmail());
        newUser.setPassword(user.getPassword());
        newUser.setFullname(user.getFullname());

        User savedUser = userRepository.save(newUser);

        Authentication auth =
                new UsernamePasswordAuthenticationToken(
                        savedUser.getEmail(),     // ✅ use savedUser
                        savedUser.getPassword()
                );

        SecurityContextHolder.getContext().setAuthentication(auth);

        // Generate JWT token
        String jwt = JwtProvider.generateToken(auth);

        AuthResponse res = new AuthResponse();
        res.setJwt(jwt);
        res.setStatus(true);
        res.setMessage("register success");

        return new ResponseEntity<>(res, HttpStatus.CREATED);
    }

    @PostMapping("/signin")
    public ResponseEntity<AuthResponse> login(@RequestBody User user) {

            String userName=user.getEmail();
            String password=user.getPassword();



        Authentication auth =authenticate(userName,password);


        SecurityContextHolder.getContext().setAuthentication(auth);

        // Generate JWT token
        String jwt = JwtProvider.generateToken(auth);

        User authUser=userRepository.findByEmail(userName);

        if(user.getTwoFactorAuth().isEnabled()) {
            AuthResponse res = new AuthResponse();
            res.setMessage("Two factor auth is enabled");
            res.setTwoFactorAuthEnabled(true);
            String otp = OtpUtils.generateOTP();

            TwoFactorOTP oldTwoFactorOTP = twoFactorOtpService.findByUser(authUser.getId());

            if(oldTwoFactorOTP!=null){
                twoFactorOtpService.deleteTwoFactorOtp(oldTwoFactorOTP);
            }
            TwoFactorOTP newTwoFactorOTP=twoFactorOtpService.createTwoFactorOtp(authUser,otp,jwt);
            emailService.sendVerificationOtpEmail(userName,otp);

            res.setSession(newTwoFactorOTP.getId());
            return new ResponseEntity<>(res,HttpStatus.ACCEPTED);

        }
        AuthResponse res = new AuthResponse();
        res.setJwt(jwt);
        res.setStatus(true);
        res.setMessage("login success");

        return new ResponseEntity<>(res, HttpStatus.CREATED);
    }
    private Authentication authenticate(String userName,String password){
        UserDetails userDetails=customUserDetailService.loadUserByUsername(userName);

        if(userDetails==null){
            throw new BadCredentialsException("invalid username");
        }
        if(!password.equals(userDetails.getPassword())){
            throw new BadCredentialsException("invalid password");
        }
        return new UsernamePasswordAuthenticationToken(userDetails,password,userDetails.getAuthorities());

    }

    @PostMapping("/two-factor/otp/{otp}")
    public ResponseEntity<AuthResponse>verifySigninOtp(@PathVariable String otp,@RequestParam String id) throws Exception {

        TwoFactorOTP twoFactorOTP=twoFactorOtpService.findById(id);

        if(twoFactorOtpService.verifyTwoFactorOtp(twoFactorOTP,otp)){
                AuthResponse res=new AuthResponse();
                res.setMessage("Two factor authentication verified");
                res.setTwoFactorAuthEnabled(true);
                res.setJwt(twoFactorOTP.getJwt());
                return new ResponseEntity<>(res,HttpStatus.OK);

        }
        throw new Exception("invalid otp");
    }
}
