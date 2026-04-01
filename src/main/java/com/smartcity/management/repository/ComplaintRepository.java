package com.smartcity.management.repository;

import com.smartcity.management.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {
    List<Complaint> findByUserOrderByCreatedAtDesc(User user);

    List<Complaint> findByDepartmentIdOrderByCreatedAtDesc(Long departmentId);

    @Query("SELECT COUNT(c) FROM Complaint c WHERE c.status = com.smartcity.management.entity.ComplaintStatus.PENDING")
    long countPending();

    @Query("SELECT COUNT(c) FROM Complaint c WHERE c.status = com.smartcity.management.entity.ComplaintStatus.RESOLVED")
    long countResolved();

    long countByStatusNot(ComplaintStatus status);

    long countByStatusNotAndPriority(ComplaintStatus status, ComplaintPriority priority);

    @Query(value = "SELECT DATE(created_at) as date, COUNT(*) as count FROM complaints WHERE created_at >= DATE_SUB(CURDATE(), INTERVAL 7 DAY) GROUP BY DATE(created_at) ORDER BY DATE(created_at) DESC", nativeQuery = true)
    List<Object[]> countComplaintsPerDay();

    @Query("SELECT c FROM Complaint c WHERE c.assignedStaff = :username OR c.assignedStaff = :name OR c.assignedStaff = :userIdStr ORDER BY c.createdAt DESC")
    List<Complaint> findByAssignedStaffInfo(String username, String name, String userIdStr);

    @Query("SELECT COUNT(c) FROM Complaint c WHERE (c.assignedStaff = :username OR c.assignedStaff = :name OR c.assignedStaff = :userIdStr) AND c.status != com.smartcity.management.entity.ComplaintStatus.RESOLVED")
    long countPendingByStaff(String username, String name, String userIdStr);

    @Query("SELECT COUNT(c) FROM Complaint c WHERE (c.assignedStaff = :username OR c.assignedStaff = :name OR c.assignedStaff = :userIdStr) AND c.status = com.smartcity.management.entity.ComplaintStatus.RESOLVED")
    long countResolvedByStaff(String username, String name, String userIdStr);

    List<Complaint> findTop5ByOrderByCreatedAtDesc();
    
    long countByDepartmentId(Long departmentId);

    @Query("SELECT c.status, COUNT(c) FROM Complaint c GROUP BY c.status")
    List<Object[]> countByStatus();

    @Query("SELECT c.priority, COUNT(c) FROM Complaint c GROUP BY c.priority")
    List<Object[]> countByPriority();

    @Query(value = "SELECT DATE_FORMAT(created_at, '%Y-%m') as month, COUNT(*) as count FROM complaints WHERE created_at >= DATE_SUB(CURDATE(), INTERVAL 12 MONTH) GROUP BY month ORDER BY month ASC", nativeQuery = true)
    List<Object[]> countComplaintsPerMonth();
}
