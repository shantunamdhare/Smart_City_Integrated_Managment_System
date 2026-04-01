package com.smartcity.management.controller;

import com.smartcity.management.entity.*;
import com.smartcity.management.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.util.StringUtils;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminDashboardController {

    @Autowired
    private NotificationService notificationService;

    private final Path fileStorageLocation = Paths.get("uploads/profiles").toAbsolutePath().normalize();

    @Autowired
    private UserService userService;

    @Autowired
    private ComplaintService complaintService;

    @Autowired
    private DepartmentService departmentService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public AdminDashboardController() {
        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            System.err.println("Could not create the directory where the uploaded files will be stored: " + ex.getMessage());
        }
    }

    @GetMapping("/dashboard-summary")
    public ResponseEntity<Map<String, Object>> getDashboardSummary() {
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalCitizens", userService.countByRole(Role.ROLE_CITIZEN));
        summary.put("totalComplaints", complaintService.countTotalComplaints());
        summary.put("resolvedComplaints", complaintService.countResolvedComplaints());
        summary.put("pendingComplaints", complaintService.countPendingComplaints());
        summary.put("totalDepartments", departmentService.countDepartments());

        return ResponseEntity.ok(summary);
    }

    @GetMapping("/departments")
    public ResponseEntity<List<Department>> getDepartments() {
        return ResponseEntity.ok(departmentService.getAllDepartments());
    }

    @GetMapping("/department-stats")
    public ResponseEntity<List<Map<String, Object>>> getDepartmentStats() {
        List<Department> departments = departmentService.getAllDepartments();
        List<Map<String, Object>> stats = new ArrayList<>();
        
        for (Department dept : departments) {
            Map<String, Object> deptStat = new HashMap<>();
            deptStat.put("id", dept.getId());
            deptStat.put("name", dept.getName());
            deptStat.put("description", dept.getDescription());
            deptStat.put("complaintCount", complaintService.countComplaintsByDepartment(dept.getId()));
            stats.add(deptStat);
        }
        
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/analytics")
    public ResponseEntity<Map<String, Object>> getAnalytics() {
        Map<String, Object> response = new HashMap<>();
        
        // 1. Complaint Status Distribution
        List<Object[]> statusRows = complaintService.getStatusDistribution();
        Map<String, Long> statusData = new HashMap<>();
        for (Object[] row : statusRows) {
            statusData.put(row[0].toString(), ((Number) row[1]).longValue());
        }
        response.put("statusDistribution", statusData);
 
        // 2. Priority Distribution
        List<Object[]> priorityRows = complaintService.getPriorityDistribution();
        Map<String, Long> priorityData = new HashMap<>();
        for (Object[] row : priorityRows) {
            priorityData.put(row[0].toString(), ((Number) row[1]).longValue());
        }
        response.put("priorityDistribution", priorityData);
 
        // 3. Monthly Trends (Last 12 Months)
        List<Object[]> monthlyRows = complaintService.getMonthlyDistribution();
        List<String> months = new ArrayList<>();
        List<Long> monthlyCounts = new ArrayList<>();
        for (Object[] row : monthlyRows) {
            months.add(row[0].toString());
            monthlyCounts.add(((Number) row[1]).longValue());
        }
        response.put("monthlyLabels", months);
        response.put("monthlyData", monthlyCounts);

        // 4. Department Performance (Already have an endpoint, but including summary here)
        List<Department> departments = departmentService.getAllDepartments();
        List<String> deptLabels = new ArrayList<>();
        List<Long> deptData = new ArrayList<>();
        for (Department d : departments) {
            deptLabels.add(d.getName());
            deptData.add(complaintService.countComplaintsByDepartment(d.getId()));
        }
        response.put("deptLabels", deptLabels);
        response.put("deptData", deptData);

        return ResponseEntity.ok(response);
    }


    @GetMapping("/system-health")
    public ResponseEntity<Map<String, Object>> getSystemHealth() {
        Runtime runtime = Runtime.getRuntime();
        Map<String, Object> health = new HashMap<>();

        long totalMemory = runtime.totalMemory() / (1024 * 1024);
        long freeMemory = runtime.freeMemory() / (1024 * 1024);
        long usedMemory = totalMemory - freeMemory;

        health.put("totalMemory", totalMemory + " MB");
        health.put("usedMemory", usedMemory + " MB");
        health.put("memoryUsage", (int) ((double) usedMemory / totalMemory * 100));
        health.put("processors", runtime.availableProcessors());
        health.put("uptime", java.lang.management.ManagementFactory.getRuntimeMXBean().getUptime() / 1000 + " seconds");
        health.put("threads", java.lang.management.ManagementFactory.getThreadMXBean().getThreadCount());

        return ResponseEntity.ok(health);
    }

    @GetMapping("/recent-activity")
    public ResponseEntity<List<Map<String, String>>> getRecentActivity() {
        List<Complaint> recentComplaints = complaintService.getRecentComplaints(5);
        List<Map<String, String>> activities = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, HH:mm");

        for (Complaint c : recentComplaints) {
            Map<String, String> act = new HashMap<>();
            act.put("title", c.getTitle() != null ? c.getTitle() : "System Alert");
            
            String userName = c.getUser() != null ? c.getUser().getName() : "Anonymous Node";
            String deptName = c.getDepartment() != null ? c.getDepartment().getName() : "General Sector";
            String priority = c.getPriority() != null ? c.getPriority().toString() : "NORMAL";
            
            act.put("desc", userName + " reported a " + priority + " priority issue in " + deptName);
            act.put("time", c.getCreatedAt() != null ? c.getCreatedAt().format(formatter) : "Recently");
            activities.add(act);
        }
        return ResponseEntity.ok(activities);
    }

    @GetMapping("/citizens")
    public ResponseEntity<List<User>> getCitizens() {
        return ResponseEntity.ok(userService.getUsersByRole(Role.ROLE_CITIZEN));
    }

    @GetMapping("/staff")
    public ResponseEntity<List<User>> getStaff() {
        List<User> list = userService.getUsersByRole(Role.ROLE_STAFF);
        System.out.println(" municipal staff count: " + list.size());
        return ResponseEntity.ok(list);
    }

    @GetMapping("/complaints")
    public ResponseEntity<List<Complaint>> getComplaints() {
        return ResponseEntity.ok(complaintService.getAllComplaints());
    }



    @PutMapping("/users/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "email", required = false) String email,
            @RequestParam(value = "phone", required = false) String phone,
            @RequestParam(value = "department", required = false) String department,
            @RequestParam(value = "status", required = false) UserStatus status,
            @RequestParam(value = "password", required = false) String password,
            @RequestParam(value = "profileImage", required = false) MultipartFile profileImage) {
        
        return userService.findById(id).map(user -> {
            if (name != null) user.setName(name);
            if (email != null) user.setEmail(email);
            if (phone != null) user.setPhone(phone);
            if (department != null) user.setDepartment(department);
            if (status != null) user.setStatus(status);
            if (password != null && !password.isEmpty()) user.setPassword(password);

            if (profileImage != null && !profileImage.isEmpty()) {
                String fileName = saveProfileImage(id, profileImage);
                if (fileName != null) {
                    user.setProfilePicture("/api/admin/uploads/profiles/" + fileName);
                }
            }
            userService.saveUser(user);
            return ResponseEntity.ok(user);
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/users/{id}/avatar")
    public ResponseEntity<?> removeUserAvatar(@PathVariable Long id) {
        return userService.findById(id).map(user -> {
            user.setProfilePicture(null);
            userService.saveUser(user);
            return ResponseEntity.ok(Collections.singletonMap("message", "Profile picture removed successfully."));
        }).orElse(ResponseEntity.notFound().build());
    }

    private String saveProfileImage(Long userId, MultipartFile profileImage) {
        try {
            String originalFilename = StringUtils.cleanPath(profileImage.getOriginalFilename());
            if (originalFilename.contains("..")) return null;
            String fileExtension = "";
            int i = originalFilename.lastIndexOf('.');
            if (i > 0) fileExtension = originalFilename.substring(i);
            String newFileName = "user_" + userId + "_" + UUID.randomUUID().toString() + fileExtension;
            Path targetLocation = this.fileStorageLocation.resolve(newFileName);
            Files.copy(profileImage.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            return newFileName;
        } catch (Exception e) {
            return null;
        }
    }

    @PostMapping("/users")
    public ResponseEntity<?> createUser(@RequestParam("name") String name,
            @RequestParam("email") String email,
            @RequestParam(value = "phone", required = false) String phone,
            @RequestParam(value = "department", required = false) String department,
            @RequestParam(value = "status", required = false) UserStatus status,
            @RequestParam(value = "password", required = false) String password,
            @RequestParam(value = "role", required = false) String role,
            @RequestParam(value = "profileImage", required = false) MultipartFile profileImage) {
        
        if (userService.findByUsernameOrEmail(email).isPresent()) {
            return ResponseEntity.badRequest().body(Collections.singletonMap("message", "A user with email/username '" + email + "' already exists in the system."));
        }

        String targetRole = (role != null) ? role.toUpperCase() : "CITIZEN";
        
        User user = User.builder()
                .name(name)
                .email(email)
                .username(email)
                .phone(phone)
                .department(department)
                .status(status != null ? status : UserStatus.ACTIVE)
                .password(password != null && !password.isEmpty() ? password : "")
                .role(Role.valueOf("ROLE_" + targetRole))
                .build();

        try {
            user = userService.saveUser(user);

            if (profileImage != null && !profileImage.isEmpty()) {
                String fileName = saveProfileImage(user.getId(), profileImage);
                if (fileName != null) {
                    user.setProfilePicture("/api/admin/uploads/profiles/" + fileName);
                    userService.saveUser(user);
                }
            }
            return ResponseEntity.status(201).body(user);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Collections.singletonMap("message", "Critical system error during node creation: " + e.getMessage()));
        }
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteById(id);
            return ResponseEntity.ok(Collections.singletonMap("message", "User node and all associated telemetry purged successfully."));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Collections.singletonMap("message", "Purge failed: " + e.getMessage()));
        }
    }

    @PutMapping("/complaints/{id}")
    public ResponseEntity<?> updateComplaint(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        return complaintService.getComplaintById(id).map(comp -> {
            if (payload.containsKey("status")) {
                ComplaintStatus newStatus = ComplaintStatus.valueOf(payload.get("status"));
                boolean isNowResolved = ComplaintStatus.RESOLVED.equals(newStatus);
                boolean wasResolved = ComplaintStatus.RESOLVED.equals(comp.getStatus());
                
                comp.setStatus(newStatus);
                
                if (isNowResolved && !wasResolved) {
                    User citizen = comp.getUser();
                    if (citizen != null) {
                        notificationService.createNotification(citizen, "Admin Directive: Your mission report [" + comp.getTitle() + "] has been archived as RESOLVED.");
                    }
                }
            }
            if (payload.containsKey("priority")) {
                comp.setPriority(ComplaintPriority.valueOf(payload.get("priority").toUpperCase()));
            }
            if (payload.containsKey("assignedStaff")) {
                String staffIdentifier = payload.get("assignedStaff");
                comp.setAssignedStaff(staffIdentifier);
                // Notify the assigned staff member
                if (staffIdentifier != null && !staffIdentifier.isEmpty()) {
                    userService.findByUsernameOrEmail(staffIdentifier).ifPresent(staff -> {
                        notificationService.createNotification(staff, "New mission assigned: " + comp.getTitle());
                    });
                }
            }
            if (payload.containsKey("adminNotes")) {
                comp.setAdminNotes(payload.get("adminNotes"));
            }
            complaintService.updateComplaint(comp);
            return ResponseEntity.ok(comp);
        }).orElse(ResponseEntity.notFound().build());
    }



    @PostMapping("/tasks")
    public ResponseEntity<?> createTask(@RequestBody Map<String, String> payload, Authentication authentication) {
        User admin = userService.getAuthenticatedUser(authentication);
        Complaint task = Complaint.builder()
                .title(payload.get("title"))
                .description(payload.get("description"))
                .priority(ComplaintPriority.valueOf(payload.getOrDefault("priority", "NORMAL").toUpperCase()))
                .assignedStaff(payload.get("assignedStaff"))
                .status(ComplaintStatus.ASSIGNED)
                .user(admin)
                .build();

        String deptName = payload.get("department");
        if (deptName != null && !deptName.isEmpty()) {
            departmentService.findByName(deptName).ifPresent(task::setDepartment);
        }

        Complaint created = complaintService.createComplaint(task);

        // Notify the assigned staff member
        String staffIdentifier = payload.get("assignedStaff");
        if (staffIdentifier != null && !staffIdentifier.isEmpty()) {
            userService.findByUsernameOrEmail(staffIdentifier).ifPresent(staff -> {
                notificationService.createNotification(staff, "Mission Alert: " + created.getTitle() + " has been deployed to your registry.");
            });
        }

        return ResponseEntity.status(201).body(created);
    }

    @GetMapping("/uploads/profiles/{filename:.+}")
    public ResponseEntity<Resource> getProfileImage(@PathVariable String filename) {
        try {
            Path filePath = this.fileStorageLocation.resolve(filename).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists()) {
                String contentType = Files.probeContentType(filePath);
                if (contentType == null) contentType = "application/octet-stream";
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                        .body(resource);
            }
        } catch (Exception ignored) {}
        return ResponseEntity.notFound().build();
    }
}
