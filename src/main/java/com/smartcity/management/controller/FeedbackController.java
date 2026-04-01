package com.smartcity.management.controller;

import com.smartcity.management.entity.Complaint;
import com.smartcity.management.entity.Feedback;
import com.smartcity.management.entity.User;
import com.smartcity.management.repository.ComplaintRepository;
import com.smartcity.management.repository.FeedbackRepository;
import com.smartcity.management.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    @Autowired
    private FeedbackRepository feedbackRepository;

    @Autowired
    private ComplaintRepository complaintRepository;

    @Autowired
    private UserService userService;

    @PostMapping
    public ResponseEntity<?> submitFeedback(Authentication authentication, @RequestBody Map<String, Object> payload) {
        User user = userService.getAuthenticatedUser(authentication);
        if (user == null) return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));

        Long complaintId = Long.valueOf(payload.get("complaintId").toString());
        Integer rating = (Integer) payload.get("rating");
        String comments = (String) payload.get("comments");

        Complaint complaint = complaintRepository.findById(complaintId).orElse(null);
        if (complaint == null || !complaint.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(404).body(Map.of("error", "Protocol not found"));
        }

        if (complaint.getFeedbacks() != null && !complaint.getFeedbacks().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Feedback has already been synchronized for this node."));
        }

        Feedback feedback = new Feedback();
        feedback.setUser(user);
        feedback.setComplaint(complaint);
        feedback.setRating(rating);
        feedback.setComments(comments);

        feedbackRepository.save(feedback);
        
        // Award points for completing the Pulse Check
        user.setPoints((user.getPoints() == null ? 0 : user.getPoints()) + 5);
        userService.saveUser(user);
        
        return ResponseEntity.ok(Map.of("message", "Feedback synchronized with nodal history"));
    }
}
