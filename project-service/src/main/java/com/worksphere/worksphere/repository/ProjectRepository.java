package com.worksphere.worksphere.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.worksphere.worksphere.entity.Project;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    boolean existsByCode(String code);
    Optional<Project> findByCode(String code);
    List<Project> findAllByOrderByCreatedAtDesc();
}
