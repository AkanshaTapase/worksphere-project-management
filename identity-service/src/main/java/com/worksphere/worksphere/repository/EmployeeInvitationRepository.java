
package com.worksphere.worksphere.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.worksphere.worksphere.entity.EmployeeInvitation;

public interface EmployeeInvitationRepository
        extends JpaRepository<EmployeeInvitation, Long> {

    Optional<EmployeeInvitation> findByTokenHash(String tokenHash);
}
