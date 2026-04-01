package com.smartcity.management.controller;

import com.smartcity.management.dto.ApiResponse;
import com.smartcity.management.dto.AuthRequest;
import com.smartcity.management.dto.AuthResponse;
import com.smartcity.management.dto.RegisterRequest;
import com.smartcity.management.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/send-otp")
    public ResponseEntity<ApiResponse<?>> sendOtp(@RequestParam String email) {
        authService.sendRegisterOtp(email);
        return ResponseEntity.ok(new ApiResponse<Void>(true, "OTP sent successfully to " + email));
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<?>> registerCitizen(@RequestBody RegisterRequest request) {
        authService.registerCitizen(request);
        return ResponseEntity.ok(new ApiResponse<Void>(true, "Citizen registered successfully"));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@RequestBody AuthRequest request) {
        AuthResponse response = authService.authenticate(request);
        return ResponseEntity.ok(new ApiResponse<AuthResponse>(true, "Login successful", response));
    }
}

