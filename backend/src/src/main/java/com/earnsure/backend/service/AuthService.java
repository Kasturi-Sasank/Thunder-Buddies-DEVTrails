package com.earnsure.backend.service;

import com.earnsure.backend.config.JwtService;
import com.earnsure.backend.dto.AuthResponse;
import com.earnsure.backend.dto.OTPRequest;
import com.earnsure.backend.dto.OTPVerifyRequest;
import com.earnsure.backend.model.OTPStore;
import com.earnsure.backend.model.User;
import com.earnsure.backend.model.UserRole;
import com.earnsure.backend.repository.OTPRepository;
import com.earnsure.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final OTPRepository otpRepository;
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;

    @Value("${otp.expiry}")
    private int otpExpiryMinutes;

    private final SecureRandom secureRandom = new SecureRandom();

    @Transactional
    public void requestOTP(OTPRequest request) {
        String phoneNumber = request.getPhoneNumber();
        String otp = String.format("%06d", secureRandom.nextInt(1000000));
        
        log.info("MOCK SMS SERVICE: OTP for {} is {}", phoneNumber, otp);

        OTPStore otpStore = OTPStore.builder()
                .phoneNumber(phoneNumber)
                .otpHash(passwordEncoder.encode(otp))
                .expiresAt(LocalDateTime.now().plusMinutes(otpExpiryMinutes))
                .build();

        otpRepository.save(otpStore);
    }

    @Transactional
    public AuthResponse verifyOTP(OTPVerifyRequest request) {
        String phoneNumber = request.getPhoneNumber();
        OTPStore otpStore = otpRepository.findById(phoneNumber)
                .orElseThrow(() -> new RuntimeException("OTP record not found for this number"));

        if (otpStore.isExpired()) {
            throw new RuntimeException("OTP has expired. Please request a new one.");
        }

        if (!passwordEncoder.matches(request.getOtp(), otpStore.getOtpHash())) {
            throw new RuntimeException("Validation failed: Invalid verification code.");
        }

        // OTP is valid, remove it to prevent reuse
        otpRepository.delete(otpStore);

        // Find or create user
        User user = userRepository.findByPhoneNumber(phoneNumber)
                .orElseGet(() -> {
                    log.info("Self-registration triggered for new phoneNumber: {}", phoneNumber);
                    User newUser = User.builder()
                            .phoneNumber(phoneNumber)
                            .fullName("EarnSure Partner") // Placeholder name
                            .role(UserRole.ROLE_USER)
                            .platform(User.Platform.ZOMATO) // Default to Zomato for now
                            .build();
                    return userRepository.save(newUser);
                });

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getPhoneNumber());
        String jwtToken = jwtService.generateToken(userDetails);

        return AuthResponse.builder()
                .token(jwtToken)
                .fullName(user.getFullName())
                .role(user.getRole().name())
                .message("Session established successfully.")
                .build();
    }
}
