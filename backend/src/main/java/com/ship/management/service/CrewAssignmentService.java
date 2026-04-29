package com.ship.management.service;

import com.ship.management.entity.CrewAssignment;
import com.ship.management.entity.CrewMember;
import com.ship.management.entity.Ship;
import com.ship.management.repository.CrewAssignmentRepository;
import com.ship.management.repository.CrewMemberRepository;
import com.ship.management.repository.ShipRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CrewAssignmentService {

    @Autowired
    private CrewAssignmentRepository crewAssignmentRepository;

    @Autowired
    private ShipRepository shipRepository;

    @Autowired
    private CrewMemberRepository crewMemberRepository;

    public Page<CrewAssignment> findAll(Pageable pageable) {
        return crewAssignmentRepository.findAll(pageable);
    }

    public List<CrewAssignment> findByShipId(Long shipId) {
        return crewAssignmentRepository.findByShipId(shipId);
    }

    public List<CrewAssignment> findByShipIdAndStatus(Long shipId, String status) {
        return crewAssignmentRepository.findByShipIdAndStatus(shipId, status);
    }

    public List<CrewAssignment> findByCrewMemberId(Long crewMemberId) {
        return crewAssignmentRepository.findByCrewMemberId(crewMemberId);
    }

    public Optional<CrewAssignment> findById(Long id) {
        return crewAssignmentRepository.findById(id);
    }

    @Transactional
    public CrewAssignment save(CrewAssignment assignment, Long shipId, Long crewMemberId) {
        Ship ship = shipRepository.findById(shipId)
                .orElseThrow(() -> new RuntimeException("船舶不存在"));
        CrewMember crewMember = crewMemberRepository.findById(crewMemberId)
                .orElseThrow(() -> new RuntimeException("船员不存在"));

        assignment.setShip(ship);
        assignment.setCrewMember(crewMember);

        if (assignment.getPosition() == null || assignment.getPosition().isEmpty()) {
            assignment.setPosition(crewMember.getPosition());
        }
        if (assignment.getRank() == null || assignment.getRank().isEmpty()) {
            assignment.setRank(crewMember.getRank());
        }

        return crewAssignmentRepository.save(assignment);
    }

    @Transactional
    public CrewAssignment update(Long id, CrewAssignment assignmentDetails) {
        CrewAssignment assignment = crewAssignmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("指派记录不存在"));

        assignment.setOnboardDate(assignmentDetails.getOnboardDate());
        assignment.setOffboardDate(assignmentDetails.getOffboardDate());
        assignment.setPosition(assignmentDetails.getPosition());
        assignment.setRank(assignmentDetails.getRank());
        assignment.setStatus(assignmentDetails.getStatus());
        assignment.setDescription(assignmentDetails.getDescription());

        return crewAssignmentRepository.save(assignment);
    }

    @Transactional
    public void deleteById(Long id) {
        crewAssignmentRepository.deleteById(id);
    }
}