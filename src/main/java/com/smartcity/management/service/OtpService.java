package com.smartcity.management.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Service
public class OtpService {

    private final Map<String, OtpData> otpCache = new ConcurrentHashMap<>();
    private final Random random = new Random();

    public String generateOtp(String email) {
        String otp = String.format("%06d", random.nextInt(1000000));
        otpCache.put(email, new OtpData(otp, System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(5)));
        return otp;
    }

    public boolean verifyOtp(String email, String otp) {
        OtpData data = otpCache.get(email);
        if (data == null || data.isExpired() || !data.getOtp().equals(otp)) {
            return false;
        }
        otpCache.remove(email);
        return true;
    }

    private static class OtpData {
        private final String otp;
        private final long expiryTime;

        public OtpData(String otp, long expiryTime) {
            this.otp = otp;
            this.expiryTime = expiryTime;
        }

        public String getOtp() {
            return otp;
        }

        public boolean isExpired() {
            return System.currentTimeMillis() > expiryTime;
        }
    }
}
