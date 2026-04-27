package com.ship.management.service;

import com.ship.management.entity.CrewMember;
import com.ship.management.repository.CrewMemberRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CrewMemberService {

    @Autowired
    private CrewMemberRepository crewMemberRepository;

    public Page<CrewMember> findAll(Pageable pageable) {
        return crewMemberRepository.findAll(pageable);
    }

    public List<CrewMember> findAll() {
        return crewMemberRepository.findAll();
    }

    public Optional<CrewMember> findById(Long id) {
        return crewMemberRepository.findById(id);
    }

    public Optional<CrewMember> findByEmployeeNumber(String employeeNumber) {
        return crewMemberRepository.findByEmployeeNumber(employeeNumber);
    }

    @Transactional
    public CrewMember save(CrewMember crewMember) {
        if (crewMember.getId() == null && crewMemberRepository.existsByEmployeeNumber(crewMember.getEmployeeNumber())) {
            throw new RuntimeException("员工编号已存在");
        }
        return crewMemberRepository.save(crewMember);
    }

    @Transactional
    public void deleteById(Long id) {
        crewMemberRepository.deleteById(id);
    }

    public List<CrewMember> findByStatus(String status) {
        return crewMemberRepository.findByStatus(status);
    }
}