package com.ship.management.repository;

import com.ship.management.entity.CrewMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CrewMemberRepository extends JpaRepository<CrewMember, Long>, JpaSpecificationExecutor<CrewMember> {
    Optional<CrewMember> findByEmployeeNumber(String employeeNumber);
    List<CrewMember> findByStatus(String status);
    Boolean existsByEmployeeNumber(String employeeNumber);
}