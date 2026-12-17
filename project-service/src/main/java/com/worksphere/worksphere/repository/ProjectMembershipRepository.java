package com.worksphere.worksphere.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.worksphere.worksphere.entity.ProjectMembership;

public interface ProjectMembershipRepository extends JpaRepository<ProjectMembership, Long> {
    boolean existsByProject_IdAndEmployeeEmpId(Long projectId, String empId);
    List<ProjectMembership> findByProject_IdOrderByEmployeeName(Long projectId);
    List<ProjectMembership> findByEmployeeEmpIdOrderByProject_Name(String empId);
}
