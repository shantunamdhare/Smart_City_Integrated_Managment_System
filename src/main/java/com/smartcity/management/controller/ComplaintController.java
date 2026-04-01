package com.smartcity.management.controller;

import com.smartcity.management.entity.Complaint;
import com.smartcity.management.entity.ComplaintStatus;
import com.smartcity.management.entity.Department;
import com.smartcity.management.entity.Role;
import com.smartcity.management.entity.User;
import com.smartcity.management.repository.DepartmentRepository;
import com.smartcity.management.service.ComplaintService;
import com.smartcity.management.service.NotificationService;
import com.smartcity.management.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.*;
import java.util.*;
@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {

    @Autowired
    private ComplaintService complaintService;

    @Autowired
    private UserService userService;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private NotificationService notificationService;

    private final Path fileStorageLocation = Paths.get("uploads/complaints").toAbsolutePath().normalize();

    public ComplaintController() {
        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            System.err.println("Could not create complaint upload directory");
        }
    }

    @PostMapping(consumes = {"multipart/form-data"})
    public ResponseEntity<?> createComplaint(Authentication authentication,
                                           @RequestParam("title") String title,
                                           @RequestParam("description") String description,
                                           @RequestParam("location") String location,
                                           @RequestParam(value = "department", required = false) String department,
                                           @RequestParam(value = "image", required = false) MultipartFile image) {
        User user = userService.getAuthenticatedUser(authentication);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized"));
        }

        Complaint.ComplaintBuilder complaintBuilder = Complaint.builder()
                .title(title)
                .description(description)
                .location(location)
                .user(user)
                .status(ComplaintStatus.PENDING);

        if (department != null && !department.isEmpty()) {
            Optional<Department> deptOpt = departmentRepository.findByName(department);
            deptOpt.ifPresent(complaintBuilder::department);
        }

        if (image != null && !image.isEmpty()) {
            try {
                String originalFilename = org.springframework.util.StringUtils.cleanPath(image.getOriginalFilename());
                String fileExtension = "";
                int i = originalFilename.lastIndexOf('.');
                if (i > 0) fileExtension = originalFilename.substring(i);
                
                String newFileName = "incident_" + UUID.randomUUID().toString() + fileExtension;
                Path targetLocation = this.fileStorageLocation.resolve(newFileName);
                Files.copy(image.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
                
                complaintBuilder.photoUrl("/api/admin/uploads/complaints/" + newFileName);
            } catch (Exception e) {
                System.err.println("Failed to save incident image: " + e.getMessage());
            }
        }

        Complaint created = complaintService.createComplaint(complaintBuilder.build());
        
        // Notify all admins about new incoming telemetry
        List<User> admins = userService.getUsersByRole(Role.ROLE_ADMIN);
        for (User admin : admins) {
            notificationService.createNotification(admin, "New telemetry broadcast: " + created.getTitle() + " submitted by " + user.getName());
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/summary")
    public ResponseEntity<?> getSummary(Authentication authentication) {
        User user = userService.getAuthenticatedUser(authentication);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized"));
        }

        List<Complaint> myComplaints = complaintService.getComplaintsByUser(user);
        long running = myComplaints.stream().filter(c -> 
            ComplaintStatus.PENDING.equals(c.getStatus()) || 
            ComplaintStatus.ASSIGNED.equals(c.getStatus()) || 
            ComplaintStatus.IN_PROGRESS.equals(c.getStatus())).count();
        long resolved = myComplaints.stream().filter(c -> ComplaintStatus.RESOLVED.equals(c.getStatus())).count();

        return ResponseEntity.ok(Map.of(
            "running", running,
            "resolved", resolved,
            "total", myComplaints.size()));
    }

    @GetMapping
    public ResponseEntity<?> getMyComplaints(Authentication authentication) {
        User user = userService.getAuthenticatedUser(authentication);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized"));
        }

        return ResponseEntity.ok(complaintService.getComplaintsByUser(user));
    }
}
