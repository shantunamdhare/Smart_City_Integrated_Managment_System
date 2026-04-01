package com.smartcity.management.service;

import com.smartcity.management.entity.*;
import com.smartcity.management.repository.ComplaintRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ComplaintService {

    @Autowired
    private ComplaintRepository complaintRepository;

    public Complaint createComplaint(Complaint complaint) {
        return complaintRepository.save(complaint);
    }

    public List<Complaint> getAllComplaints() {
        return complaintRepository.findAll();
    }

    public List<Complaint> getComplaintsByUser(User user) {
        return complaintRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public Optional<Complaint> getComplaintById(Long id) {
        return complaintRepository.findById(id);
    }

    public Complaint updateComplaint(Complaint complaint) {
        return complaintRepository.save(complaint);
    }

    public long countOpenComplaints() {
        return complaintRepository.countByStatusNot(ComplaintStatus.RESOLVED);
    }

    public long countCriticalComplaints() {
        return complaintRepository.countByStatusNotAndPriority(ComplaintStatus.RESOLVED, ComplaintPriority.CRITICAL);
    }

    public List<Complaint> getRecentComplaints(int limit) {
        return complaintRepository.findTop5ByOrderByCreatedAtDesc();
    }

    public List<Object[]> countComplaintsPerDay() {
        return complaintRepository.countComplaintsPerDay();
    }

    public List<Complaint> getTasksForStaff(String username, String name, Long id) {
        return complaintRepository.findByAssignedStaffInfo(username, name, String.valueOf(id));
    }

    public long countPendingTasksForStaff(String username, String name, Long id) {
        return complaintRepository.countPendingByStaff(username, name, String.valueOf(id));
    }

    public long countResolvedTasksForStaff(String username, String name, Long id) {
        return complaintRepository.countResolvedByStaff(username, name, String.valueOf(id));
    }

    public List<Complaint> getComplaintsByDepartment(Long departmentId) {
        return complaintRepository.findByDepartmentIdOrderByCreatedAtDesc(departmentId);
    }

    public long countComplaintsByDepartment(Long departmentId) {
        return complaintRepository.countByDepartmentId(departmentId);
    }

    public long countTotalComplaints() {
        return complaintRepository.count();
    }

    public long countResolvedComplaints() {
        return complaintRepository.countResolved();
    }

    public long countPendingComplaints() {
        return complaintRepository.countPending();
    }

    public List<Object[]> getStatusDistribution() {
        return complaintRepository.countByStatus();
    }

    public List<Object[]> getPriorityDistribution() {
        return complaintRepository.countByPriority();
    }

    public List<Object[]> getMonthlyDistribution() {
        return complaintRepository.countComplaintsPerMonth();
    }
}
