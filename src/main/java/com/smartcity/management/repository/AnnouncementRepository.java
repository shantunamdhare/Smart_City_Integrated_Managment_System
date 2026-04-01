package com.smartcity.management.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.smartcity.management.entity.Announcement;
import java.util.List;

public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {
    List<Announcement> findTop5ByOrderByCreatedAtDesc();
}
