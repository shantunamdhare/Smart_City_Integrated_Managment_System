package com.smartcity.management.controller;

import com.smartcity.management.entity.Announcement;
import com.smartcity.management.entity.User;
import com.smartcity.management.repository.AnnouncementRepository;
import com.smartcity.management.service.NotificationService;
import com.smartcity.management.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/announcements")
public class AnnouncementController {

    @Autowired
    private AnnouncementRepository announcementRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private NotificationService notificationService;

    @GetMapping
    public List<Announcement> getLatestAnnouncements() {
        return announcementRepository.findTop5ByOrderByCreatedAtDesc();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Announcement> createAnnouncement(@RequestBody Announcement announcement) {
        Announcement saved = announcementRepository.save(announcement);
        
        // Notify all users about the global broadcast
        List<User> allUsers = userService.findAll();
        for (User u : allUsers) {
            notificationService.createNotification(u, "Global Protocol Broadcast: " + saved.getTitle());
        }
        
        return ResponseEntity.ok(saved);
    }
}
