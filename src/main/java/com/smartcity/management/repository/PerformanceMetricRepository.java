package com.smartcity.management.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.smartcity.management.entity.*;

public interface PerformanceMetricRepository extends JpaRepository<PerformanceMetric, Long> {
    java.util.List<PerformanceMetric> findByDepartmentIdOrderByCalculatedAtDesc(Long departmentId);
}
