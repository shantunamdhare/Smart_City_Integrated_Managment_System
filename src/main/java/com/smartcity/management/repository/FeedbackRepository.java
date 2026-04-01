package com.smartcity.management.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.smartcity.management.entity.*;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
}

