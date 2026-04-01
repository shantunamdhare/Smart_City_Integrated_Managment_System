package com.smartcity.management.service;

import com.smartcity.management.entity.PerformanceMetric;
import com.smartcity.management.repository.PerformanceMetricRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PerformanceMetricService {
    @Autowired
    private PerformanceMetricRepository performanceMetricRepository;

    public List<PerformanceMetric> getMetricsByDepartment(Long departmentId) {
        return performanceMetricRepository.findByDepartmentIdOrderByCalculatedAtDesc(departmentId);
    }
}
