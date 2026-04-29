package com.ship.management.service;

import com.ship.management.entity.CrewMember;
import com.ship.management.entity.Ship;
import com.ship.management.entity.VoyageLog;
import com.ship.management.entity.VoyagePlan;
import com.ship.management.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class VoyagePlanService {

    @Autowired
    private VoyagePlanRepository voyagePlanRepository;

    @Autowired
    private ShipRepository shipRepository;

    @Autowired
    private CrewMemberRepository crewMemberRepository;

    @Autowired
    private VoyageLogRepository voyageLogRepository;

    @Autowired
    private VoyageLogService voyageLogService;

    public Page<VoyagePlan> findAll(Pageable pageable) {
        return voyagePlanRepository.findAll(pageable);
    }

    public List<VoyagePlan> findByShipId(Long shipId) {
        return voyagePlanRepository.findByShipIdOrderByCreatedAtDesc(shipId);
    }

    public List<VoyagePlan> findByStatus(String status) {
        return voyagePlanRepository.findByStatusOrderByCreatedAtDesc(status);
    }

    public List<VoyagePlan> findByShipIdAndStatus(Long shipId, String status) {
        return voyagePlanRepository.findByShipIdAndStatusOrderByCreatedAtDesc(shipId, status);
    }

    public Optional<VoyagePlan> findById(Long id) {
        return voyagePlanRepository.findById(id);
    }

    public VoyagePlan findByVoyageNumber(String voyageNumber) {
        return voyagePlanRepository.findByVoyageNumber(voyageNumber);
    }

    @Transactional
    public VoyagePlan save(VoyagePlan voyagePlan, Long shipId, Long captainId) {
        Ship ship = shipRepository.findById(shipId)
                .orElseThrow(() -> new RuntimeException("船舶不存在"));
        voyagePlan.setShip(ship);

        if (captainId != null) {
            CrewMember captain = crewMemberRepository.findById(captainId)
                    .orElseThrow(() -> new RuntimeException("船长不存在"));
            voyagePlan.setCaptain(captain);
        }

        if (voyagePlan.getVoyageNumber() == null || voyagePlan.getVoyageNumber().isEmpty()) {
            voyagePlan.setVoyageNumber("VOY-" + System.currentTimeMillis());
        }

        return voyagePlanRepository.save(voyagePlan);
    }

    @Transactional
    public VoyagePlan update(Long id, VoyagePlan planDetails, Long captainId) {
        VoyagePlan plan = voyagePlanRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("航次计划不存在"));

        plan.setVoyageType(planDetails.getVoyageType());
        plan.setPlannedDepartureTime(planDetails.getPlannedDepartureTime());
        plan.setDeparturePort(planDetails.getDeparturePort());
        plan.setPlannedArrivalTime(planDetails.getPlannedArrivalTime());
        plan.setArrivalPort(planDetails.getArrivalPort());
        plan.setActualDepartureTime(planDetails.getActualDepartureTime());
        plan.setActualArrivalTime(planDetails.getActualArrivalTime());
        plan.setPlannedLoadingStartTime(planDetails.getPlannedLoadingStartTime());
        plan.setPlannedLoadingEndTime(planDetails.getPlannedLoadingEndTime());
        plan.setPlannedUnloadingStartTime(planDetails.getPlannedUnloadingStartTime());
        plan.setPlannedUnloadingEndTime(planDetails.getPlannedUnloadingEndTime());
        plan.setActualLoadingStartTime(planDetails.getActualLoadingStartTime());
        plan.setActualLoadingEndTime(planDetails.getActualLoadingEndTime());
        plan.setActualUnloadingStartTime(planDetails.getActualUnloadingStartTime());
        plan.setActualUnloadingEndTime(planDetails.getActualUnloadingEndTime());
        plan.setCargoType(planDetails.getCargoType());
        plan.setCargoWeight(planDetails.getCargoWeight());
        plan.setCargoDescription(planDetails.getCargoDescription());
        plan.setPlannedRoute(planDetails.getPlannedRoute());
        plan.setActualRoute(planDetails.getActualRoute());
        plan.setDelayReason(planDetails.getDelayReason());
        plan.setDelayAnalysis(planDetails.getDelayAnalysis());
        plan.setStatus(planDetails.getStatus());
        plan.setDescription(planDetails.getDescription());

        if (captainId != null) {
            CrewMember captain = crewMemberRepository.findById(captainId)
                    .orElseThrow(() -> new RuntimeException("船长不存在"));
            plan.setCaptain(captain);
        }

        calculateDelayHours(plan);

        return voyagePlanRepository.save(plan);
    }

    @Transactional
    public VoyagePlan startVoyage(Long id, LocalDateTime actualDepartureTime) {
        VoyagePlan plan = voyagePlanRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("航次计划不存在"));

        if (!"DRAFT".equals(plan.getStatus()) && !"SCHEDULED".equals(plan.getStatus())) {
            throw new RuntimeException("该航次状态不允许开始");
        }

        if (actualDepartureTime == null) {
            actualDepartureTime = LocalDateTime.now();
        }
        plan.setActualDepartureTime(actualDepartureTime);
        plan.setStatus("IN_PROGRESS");

        return voyagePlanRepository.save(plan);
    }

    @Transactional
    public VoyagePlan completeVoyage(Long id, LocalDateTime actualArrivalTime, String actualRoute, String delayReason, String delayAnalysis) {
        VoyagePlan plan = voyagePlanRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("航次计划不存在"));

        if (!"IN_PROGRESS".equals(plan.getStatus())) {
            throw new RuntimeException("该航次尚未开始");
        }

        if (actualArrivalTime == null) {
            actualArrivalTime = LocalDateTime.now();
        }
        plan.setActualArrivalTime(actualArrivalTime);
        plan.setActualRoute(actualRoute);
        plan.setDelayReason(delayReason);
        plan.setDelayAnalysis(delayAnalysis);
        plan.setStatus("COMPLETED");

        calculateDelayHours(plan);

        return voyagePlanRepository.save(plan);
    }

    @Transactional
    public VoyagePlan cancelVoyage(Long id, String reason) {
        VoyagePlan plan = voyagePlanRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("航次计划不存在"));

        if ("COMPLETED".equals(plan.getStatus())) {
            throw new RuntimeException("已完成的航次无法取消");
        }

        plan.setStatus("CANCELLED");
        if (plan.getDescription() != null) {
            plan.setDescription(plan.getDescription() + " - 取消原因: " + reason);
        } else {
            plan.setDescription("取消原因: " + reason);
        }

        return voyagePlanRepository.save(plan);
    }

    @Transactional
    public VoyageLog addVoyageLog(Long voyagePlanId, VoyageLog voyageLog) {
        VoyagePlan plan = voyagePlanRepository.findById(voyagePlanId)
                .orElseThrow(() -> new RuntimeException("航次计划不存在"));

        voyageLog.setVoyagePlan(plan);
        voyageLog.setVoyageNumber(plan.getVoyageNumber());

        return voyageLogService.save(voyageLog, plan.getShip().getId());
    }

    public List<VoyageLog> getVoyageLogsByPlanId(Long voyagePlanId) {
        VoyagePlan plan = voyagePlanRepository.findById(voyagePlanId)
                .orElseThrow(() -> new RuntimeException("航次计划不存在"));
        
        return voyageLogRepository.findByVoyageNumber(plan.getVoyageNumber());
    }

    private void calculateDelayHours(VoyagePlan plan) {
        if (plan.getPlannedArrivalTime() != null && plan.getActualArrivalTime() != null) {
            Duration duration = Duration.between(plan.getPlannedArrivalTime(), plan.getActualArrivalTime());
            BigDecimal delayHours = BigDecimal.valueOf(duration.toMinutes())
                    .divide(BigDecimal.valueOf(60), 2, BigDecimal.ROUND_HALF_UP);
            plan.setDelayHours(delayHours);
        }
    }

    @Transactional
    public void deleteById(Long id) {
        voyagePlanRepository.deleteById(id);
    }
}
