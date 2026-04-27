package com.ship.management.repository;

import com.ship.management.entity.CrewAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CrewAssignmentRepository extends JpaRepository<CrewAssignment, Long>, JpaSpecificationExecutor<CrewAssignment> {
    List<CrewAssignment> findByShipId(Long shipId);
    List<CrewAssignment> findByCrewMemberId(Long crewMemberId);
    List<CrewAssignment> findByStatus(String status);
    List<CrewAssignment> findByShipIdAndStatus(Long shipId, String status);
}