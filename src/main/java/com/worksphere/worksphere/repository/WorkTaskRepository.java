package com.worksphere.worksphere.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.worksphere.worksphere.entity.TaskStatus;
import com.worksphere.worksphere.entity.WorkTask;

public interface WorkTaskRepository extends JpaRepository<WorkTask, Long> {
    List<WorkTask> findAllByOrderByDueDateAsc();
    List<WorkTask> findByProject_IdOrderByDueDateAsc(Long projectId);
    List<WorkTask> findByAssignee_User_EmailOrderByDueDateAsc(String email);
    boolean existsByProject_IdAndAssignee_IdAndStatusNot(Long projectId, Long employeeId, TaskStatus status);
    boolean existsByProject_IdAndStatusNot(Long projectId, TaskStatus status);
}
