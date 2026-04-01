package com.smartcity.management.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterRequest {
    private String name;
    private String username;
    private String email;
    private String password;
    private String phone;
    private String role;
    private String otp;
}
