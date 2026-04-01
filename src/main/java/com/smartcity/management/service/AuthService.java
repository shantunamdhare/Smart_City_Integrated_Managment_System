package com.smartcity.management.service;

import com.smartcity.management.dto.AuthRequest;
import com.smartcity.management.dto.AuthResponse;
import com.smartcity.management.dto.RegisterRequest;
import com.smartcity.management.entity.Role;
import com.smartcity.management.entity.User;
import com.smartcity.management.entity.UserStatus;
import com.smartcity.management.repository.UserRepository;
import com.smartcity.management.security.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private OtpService otpService;

    public void sendRegisterOtp(String email) {
        String otp = otpService.generateOtp(email);
        emailService.sendOtp(email, otp);
    }

    public void registerCitizen(RegisterRequest request) {
        if (!otpService.verifyOtp(request.getEmail(), request.getOtp())) {
            throw new RuntimeException("Invalid or expired OTP");
        }
        Optional<User> existing = userRepository.findByUsername(request.getUsername());
        if (existing.isPresent()) {
            throw new RuntimeException("Username already exists");
        }
        Role userRole = Role.ROLE_CITIZEN;
        if (request.getRole() != null && !request.getRole().isEmpty()) {
            try {
                userRole = Role.valueOf("ROLE_" + request.getRole().toUpperCase());
            } catch (Exception e) {
            }
        }
        User user = User.builder()
                .name(request.getName())
                .username(request.getUsername())
                .email(request.getEmail())
                .password(request.getPassword())
                .phone(request.getPhone())
                .role(userRole)
                .status(UserStatus.ACTIVE)
                .points(0)
                .build();
        userRepository.save(user);
    }

    public AuthResponse authenticate(AuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

        final UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUsername());
        final String token = jwtUtils.generateToken(userDetails);

        User user = userRepository.findByUsername(request.getUsername())
                .or(() -> userRepository.findByEmail(request.getUsername()))
                .get();
        if (UserStatus.BLOCKED.equals(user.getStatus())) {
            throw new RuntimeException("User account is blocked by Admin.");
        }

        return AuthResponse.builder()
                .token(token)
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .name(user.getName())
                .profilePicture(user.getProfilePicture())
                .role(user.getRole().name())
                .build();
    }
}
