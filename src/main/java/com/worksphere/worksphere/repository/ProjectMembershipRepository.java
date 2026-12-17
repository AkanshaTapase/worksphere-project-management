package com.worksphere.worksphere.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.worksphere.worksphere.entity.ProjectMembership;

public interface ProjectMembershipRepository extends JpaRepository<ProjectMembership, Long> {
    boolean existsByProject_IdAndEmployee_Id(Long projectId, Long employeeId);
    Optional<ProjectMembership> findByProject_IdAndEmployee_EmpId(Long projectId, String empId);
    List<ProjectMembership> findByProject_IdOrderByEmployee_Name(Long projectId);
    List<ProjectMembership> findByEmployee_User_EmailOrderByProject_Name(String email);
    void deleteByProject_IdAndEmployee_Id(Long projectId, Long employeeId);
}
