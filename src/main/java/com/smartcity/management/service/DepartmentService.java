package com.smartcity.management.service;

import com.smartcity.management.entity.Department;
import com.smartcity.management.repository.DepartmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class DepartmentService {

    @Autowired
    private DepartmentRepository departmentRepository;

    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    public Optional<Department> findByName(String name) {
        return departmentRepository.findByName(name);
    }

    public long countDepartments() {
        return departmentRepository.count();
    }
}
