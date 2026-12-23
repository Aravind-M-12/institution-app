package com.example.institution.repository;

import com.example.institution.entity.StaffRole;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StaffRoleRepository extends JpaRepository<StaffRole, Long> {

    List<StaffRole> findAllByInstitutionId(Long institutionId);

    Optional<StaffRole> findByIdAndInstitutionId(Long id, Long institutionId);
}
