package com.smartcity.management.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.smartcity.management.entity.*;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUserOrderByCreatedAtDesc(User user);
    List<Notification> findByUserAndIsReadFalse(User user);
}

