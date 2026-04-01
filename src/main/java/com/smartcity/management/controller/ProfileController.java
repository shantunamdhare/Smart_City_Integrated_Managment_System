package com.smartcity.management.controller;

import com.smartcity.management.entity.User;
import com.smartcity.management.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.*;
import java.util.*;

@RestController
@RequestMapping("/api/profile/hub")
public class ProfileController {

    private final Path fileStorageLocation = Paths.get("uploads/profiles").toAbsolutePath().normalize();

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public ProfileController() {
        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            System.out.println("Could not create the directory where the uploaded files will be stored.");
        }
    }

    @PostMapping("/avatar")
    public ResponseEntity<?> uploadAvatar(Authentication authentication,
            @RequestParam("profileImage") MultipartFile profileImage) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).body(Collections.singletonMap("error", "Unauthorized"));
        }
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElse(userRepository.findByEmail(username).orElse(null));

        if (user == null) {
            return ResponseEntity.status(404).body(Collections.singletonMap("error", "User not found"));
        }

        if (profileImage != null && !profileImage.isEmpty()) {
            try {
                String originalFilename = org.springframework.util.StringUtils
                        .cleanPath(Objects.requireNonNull(profileImage.getOriginalFilename()));
                if (originalFilename.contains(".."))
                    return ResponseEntity.badRequest().body(Collections.singletonMap("error", "Invalid file name"));

                String fileExtension = "";
                int i = originalFilename.lastIndexOf('.');
                if (i > 0)
                    fileExtension = originalFilename.substring(i);

                String newFileName = "user_" + user.getId() + "_" + UUID.randomUUID().toString() + fileExtension;
                Path targetLocation = this.fileStorageLocation.resolve(newFileName);
                Files.copy(profileImage.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
                user.setProfilePicture("/api/admin/uploads/profiles/" + newFileName); // Consistent mapped path
                userRepository.save(user);
                return ResponseEntity.ok(user);
            } catch (Exception e) {
                return ResponseEntity.internalServerError()
                        .body(Collections.singletonMap("error", "Could not upload file: " + e.getMessage()));
            }
        }
        return ResponseEntity.badRequest().body(Collections.singletonMap("error", "Missing or empty file"));
    }

    @DeleteMapping("/avatar")
    public ResponseEntity<?> deleteAvatar(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).body(Collections.singletonMap("error", "Unauthorized"));
        }

        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElse(userRepository.findByEmail(username).orElse(null));

        if (user == null) {
            return ResponseEntity.status(404).body(Collections.singletonMap("error", "User not found"));
        }

        String currentAvatar = user.getProfilePicture();
        if (currentAvatar != null && !currentAvatar.isEmpty()) {
            try {
                // Extract filename from the URL, e.g., /api/admin/uploads/profiles/user_xxx.jpg
                String filename = currentAvatar.substring(currentAvatar.lastIndexOf('/') + 1);
                Path filePath = this.fileStorageLocation.resolve(filename).normalize();
                Files.deleteIfExists(filePath);
            } catch (Exception e) {
                System.out.println("Error deleting avatar file: " + e.getMessage());
            }
        }

        user.setProfilePicture(null);
        userRepository.save(user);

        return ResponseEntity.ok(user);
    }

    @PutMapping("/update")
    public ResponseEntity<?> updateProfile(Authentication authentication, @RequestBody Map<String, String> payload) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).body(Collections.singletonMap("error", "Unauthorized"));
        }
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElse(userRepository.findByEmail(username).orElse(null));

        if (user == null) {
            return ResponseEntity.status(404).body(Collections.singletonMap("error", "User not found"));
        }

        try {
            user.setName(payload.get("name"));
            user.setPhone(payload.get("phone"));
            String newEmail = payload.get("email");
            if (newEmail != null && !newEmail.isEmpty()) {
                // Check if email is already taken by another user
                Optional<User> emailOwner = userRepository.findByEmail(newEmail);
                if (emailOwner.isPresent() && !emailOwner.get().getId().equals(user.getId())) {
                    return ResponseEntity.badRequest().body(Collections.singletonMap("error", "Email '"+newEmail+"' is already registered to another personnel node."));
                }
                user.setEmail(newEmail);
            }

            String newPassword = payload.get("password");
            if (newPassword != null && !newPassword.trim().isEmpty()) {
                user.setPassword(newPassword.trim());
            }

            userRepository.save(user);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Collections.singletonMap("error", "Profile update synchronization interrupted: " + e.getMessage()));
        }
    }
}
