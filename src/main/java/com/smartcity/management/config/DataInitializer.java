package com.smartcity.management.config;

import com.smartcity.management.entity.*;
import com.smartcity.management.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDatabase(UserRepository userRepository, 
                                 DepartmentRepository departmentRepository,
                                 ComplaintRepository complaintRepository,
                                 PasswordEncoder passwordEncoder) {
        return args -> {
            // 1. Seed Default Users
            if (userRepository.count() == 0) {
                updateOrCreateUser(userRepository, passwordEncoder, "admin", "System Admin", "admin@smartcity.gov", "admin123", "1234567890", Role.ROLE_ADMIN, UserStatus.ACTIVE, 0, "Administration");
                updateOrCreateUser(userRepository, passwordEncoder, "staff", "Jane Staff", "staff@smartcity.gov", "staff123", "1234567891", Role.ROLE_STAFF, UserStatus.ACTIVE, 0, "Water Network");
                updateOrCreateUser(userRepository, passwordEncoder, "staff2", "Robert Technician", "robert@smartcity.gov", "staff123", "1234567893", Role.ROLE_STAFF, UserStatus.ACTIVE, 0, "Power Grid");
                updateOrCreateUser(userRepository, passwordEncoder, "staff3", "Michael Dispatcher", "michael@smartcity.gov", "staff123", "1234567896", Role.ROLE_STAFF, UserStatus.ACTIVE, 0, "Traffic Control");
                updateOrCreateUser(userRepository, passwordEncoder, "citizen", "John Citizen", "john@example.com", "citizen123", "1234567892", Role.ROLE_CITIZEN, UserStatus.ACTIVE, 15, null);
                updateOrCreateUser(userRepository, passwordEncoder, "sarah", "Sarah Miller", "sarah@example.com", "citizen123", "1234567895", Role.ROLE_CITIZEN, UserStatus.ACTIVE, 50, null);
                updateOrCreateUser(userRepository, passwordEncoder, "node_88", "Urban Node 88", "node88@city.net", "node123", "1234567800", Role.ROLE_CITIZEN, UserStatus.ACTIVE, 120, null);
            }

            // 2. Cleanup and Sync Departments
            // We only keep these 5 specific departments as requested
            java.util.List<String> allowedDepts = java.util.Arrays.asList(
                "Traffic", "Water Management", "Electricity", "Waste Management", "Pollution Department"
            );

            // Remove any department that is NOT in our allowed list
            departmentRepository.findAll().stream()
                .filter(d -> !allowedDepts.contains(d.getName()))
                .forEach(d -> {
                    // Update complaints linked to deleted departments to 'null' or re-assign to avoid FK constraints
                    complaintRepository.findAll().stream()
                        .filter(c -> c.getDepartment() != null && c.getDepartment().getId().equals(d.getId()))
                        .forEach(c -> {
                            c.setDepartment(null);
                            complaintRepository.save(c);
                        });
                    departmentRepository.delete(d);
                });

            // Ensure only the 5 specific departments exist
            ensureDepartment(departmentRepository, "Traffic", "Manages city traffic and roads");
            ensureDepartment(departmentRepository, "Water Management", "Manages water supply and sewage");
            ensureDepartment(departmentRepository, "Electricity", "Manages electricity and lighting");
            ensureDepartment(departmentRepository, "Waste Management", "Manages waste and cleanliness");
            ensureDepartment(departmentRepository, "Pollution Department", "Monitors air, water, and noise pollution levels");

            // 3. Create Sample Complaints (Genuine Data)
            if (complaintRepository.count() == 0) {
                User defaultUser = userRepository.findByUsername("citizen").orElseGet(() -> userRepository.findAll().stream().findFirst().orElse(null));
                if (defaultUser != null) {
                    Department trafficDept = departmentRepository.findAll().stream().filter(d -> d.getName().equals("Traffic")).findFirst().orElse(null);
                    Department waterDept = departmentRepository.findAll().stream().filter(d -> d.getName().equals("Water Management")).findFirst().orElse(null);
                    Department powerDept = departmentRepository.findAll().stream().filter(d -> d.getName().equals("Electricity")).findFirst().orElse(null);
                    Department wasteDept = departmentRepository.findAll().stream().filter(d -> d.getName().equals("Waste Management")).findFirst().orElse(null);
                    Department pollutionDept = departmentRepository.findAll().stream().filter(d -> d.getName().equals("Pollution Department")).findFirst().orElse(null);

                    // 12 Months of Data
                    java.time.LocalDateTime now = java.time.LocalDateTime.now();
                    
                    // Month -1
                    seedComplaint(complaintRepository, "Traffic Congestion at Main Hub", "Heavy traffic due to signal failure", defaultUser, trafficDept, "Main Hub", ComplaintStatus.RESOLVED, ComplaintPriority.HIGH, now.minusMonths(1).minusDays(5));
                    seedComplaint(complaintRepository, "Water Leakage", "Pipe leak in residential zone", defaultUser, waterDept, "Sector 4", ComplaintStatus.RESOLVED, ComplaintPriority.NORMAL, now.minusMonths(1).minusDays(10));
                    
                    // Month -2
                    seedComplaint(complaintRepository, "Garbage Pileup", "Waste collection delayed for 3 days", defaultUser, wasteDept, "Node 55", ComplaintStatus.RESOLVED, ComplaintPriority.NORMAL, now.minusMonths(2).minusDays(2));
                    seedComplaint(complaintRepository, "High Noise Levels", "Night shift construction noise", defaultUser, pollutionDept, "North Block", ComplaintStatus.REJECTED, ComplaintPriority.NORMAL, now.minusMonths(2).minusDays(15));
                    
                    // Month -3
                    seedComplaint(complaintRepository, "Power Spike", "Frequent voltage fluctuations damaging equipment", defaultUser, powerDept, "Indus Ave", ComplaintStatus.RESOLVED, ComplaintPriority.CRITICAL, now.minusMonths(3));
                    
                    // Recent Data (Current Month)
                    complaintRepository.save(Complaint.builder()
                        .title("Main Gate Signal Dysfunction")
                        .description("Traffic light stuck on red causing major congestion.")
                        .user(defaultUser)
                        .department(trafficDept)
                        .location("Main City Entrance Gate")
                        .status(ComplaintStatus.PENDING)
                        .priority(ComplaintPriority.HIGH)
                        .adminNotes("Signal calibration team scheduled for next dispatch cycle.")
                        .createdAt(now.minusDays(1)).build());

                    complaintRepository.save(Complaint.builder()
                        .title("Water Main Burst")
                        .description("Significant flooding on 5th Avenue due to pipe rupture.")
                        .user(defaultUser)
                        .department(waterDept)
                        .location("5th Avenue Crossing")
                        .status(ComplaintStatus.RESOLVED)
                        .priority(ComplaintPriority.CRITICAL)
                        .assignedStaff("staff")
                        .adminNotes("Main valve secured. Pipe section replaced. Service restored and pressure stabilized.")
                        .createdAt(now.minusHours(5)).build());

                    complaintRepository.save(Complaint.builder()
                        .title("Power Grid Fault")
                        .description("Transformer sparking near Sector 7 substation.")
                        .user(defaultUser)
                        .department(powerDept)
                        .location("Sector 7 Substation, North Block")
                        .status(ComplaintStatus.IN_PROGRESS)
                        .priority(ComplaintPriority.CRITICAL)
                        .assignedStaff("staff2")
                        .adminNotes("Field Unit Alpha deployed. Transformer isolation in progress. Expected restoration: 2 hours.")
                        .createdAt(now.minusHours(2)).build());

                    complaintRepository.save(Complaint.builder()
                        .title("Sewage Overflow")
                        .description("Critical block detected in the sanitation network pipelines.")
                        .user(defaultUser)
                        .department(wasteDept)
                        .location("Central Sewage Line, Block C")
                        .status(ComplaintStatus.RESOLVED)
                        .priority(ComplaintPriority.HIGH)
                        .assignedStaff("Robert Technician")
                        .adminNotes("Blockage cleared. System flushed and pressure normalized.")
                        .createdAt(now.minusDays(3)).build());
                    
                    complaintRepository.save(Complaint.builder()
                        .title("Waste Accumulation")
                        .description("Trash bins overflow at Node 77 haven't been cleared for 48 hours.")
                        .user(defaultUser)
                        .department(wasteDept)
                        .location("Node 77, Public Park")
                        .status(ComplaintStatus.PENDING)
                        .priority(ComplaintPriority.NORMAL)
                        .adminNotes("Collection scheduled for next morning.")
                        .createdAt(now.minusMinutes(45)).build());

                    seedComplaint(complaintRepository, "Air Quality Alert", "PM2.5 levels exceeding safety limits in Sector 12", defaultUser, pollutionDept, "Sector 12 Industrial Zone", ComplaintStatus.PENDING, ComplaintPriority.HIGH, now.minusHours(10));
                }
            }
        };
    }

    private void seedComplaint(ComplaintRepository repo, String title, String desc, User user, Department dept, String loc, ComplaintStatus status, ComplaintPriority priority, java.time.LocalDateTime date) {
        repo.save(Complaint.builder()
            .title(title).description(desc).user(user).department(dept)
            .location(loc).status(status).priority(priority).createdAt(date).build());
    }

    private void ensureDepartment(DepartmentRepository departmentRepository, String name, String description) {
        if (departmentRepository.findByName(name).isEmpty()) {
            departmentRepository.save(new Department(null, name, description));
        }
    }

    private void updateOrCreateUser(UserRepository userRepository, PasswordEncoder passwordEncoder, String username, String name, String email, String password, String phone, Role role, UserStatus status, Integer points, String department) {
        User user = userRepository.findByUsername(username).orElse(new User());
        user.setName(name);
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(password);
        user.setPhone(phone);
        user.setRole(role);
        user.setStatus(status);
        user.setPoints(points);
        user.setDepartment(department);
        userRepository.save(user);
    }
}
