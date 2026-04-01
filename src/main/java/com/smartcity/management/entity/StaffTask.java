package com.smartcity.management.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "staff_tasks")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StaffTask {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "staff_id", nullable = false)
    private User staff;

    @ManyToOne
    @JoinColumn(name = "complaint_id", nullable = false)
    private Complaint complaint;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private TaskStatus taskStatus = TaskStatus.ASSIGNED;

    private LocalDateTime assignedAt;
    private LocalDateTime completedAt;

    @PrePersist
    protected void onCreate() {
        if (assignedAt == null) {
            assignedAt = LocalDateTime.now();
        }
        if (taskStatus == null) {
            taskStatus = TaskStatus.ASSIGNED;
        }
    }
}
