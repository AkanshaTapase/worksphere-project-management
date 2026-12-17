package com.worksphere.worksphere.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.worksphere.worksphere.entity.TaskStatus;
import com.worksphere.worksphere.entity.WorkTask;

public interface WorkTaskRepository extends JpaRepository<WorkTask, Long> {
    List<WorkTask> findAllByOrderByDueDateAsc();
    List<WorkTask> findByProjectIdOrderByDueDateAsc(Long projectId);
    List<WorkTask> findByAssigneeEmpIdOrderByDueDateAsc(String empId);
}
