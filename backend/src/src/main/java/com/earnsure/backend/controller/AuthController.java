package com.earnsure.backend.controller;

import com.earnsure.backend.dto.AuthResponse;
import com.earnsure.backend.dto.OTPRequest;
import com.earnsure.backend.dto.OTPVerifyRequest;
import com.earnsure.backend.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/request-otp")
    public ResponseEntity<String> requestOTP(@Valid @RequestBody OTPRequest request) {
        authService.requestOTP(request);
        return ResponseEntity.ok("OTP successfully generated and sent to " + request.getPhoneNumber());
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<AuthResponse> verifyOTP(@Valid @RequestBody OTPVerifyRequest request) {
        AuthResponse response = authService.verifyOTP(request);
        return ResponseEntity.ok(response);
    }
}
