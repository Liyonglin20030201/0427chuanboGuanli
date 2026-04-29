package com.ship.management.service;

import com.ship.management.entity.CrewMember;
import com.ship.management.entity.Ship;
import com.ship.management.entity.ShipStatusHistory;
import com.ship.management.entity.VoyageLog;
import com.ship.management.entity.VoyagePlan;
import com.ship.management.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.StringJoiner;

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

    @Autowired
    private ShipStatusService shipStatusService;

    private static final BigDecimal ROUTE_DEVIATION_THRESHOLD = new BigDecimal("10");
    private static final BigDecimal MIN_SPEED_THRESHOLD = new BigDecimal("5");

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
    public VoyagePlan completeVoyage(Long id) {
        VoyagePlan plan = voyagePlanRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("航次计划不存在"));

        if (!"IN_PROGRESS".equals(plan.getStatus())) {
            throw new RuntimeException("该航次尚未开始");
        }

        LocalDateTime actualArrivalTime = LocalDateTime.now();
        plan.setActualArrivalTime(actualArrivalTime);
        plan.setStatus("COMPLETED");

        calculateDelayHours(plan);

        performAutomatedAnalysis(plan);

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
                    .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
            plan.setDelayHours(delayHours);
        }
    }

    private void performAutomatedAnalysis(VoyagePlan plan) {
        Long shipId = plan.getShip().getId();
        LocalDateTime startTime = plan.getActualDepartureTime();
        LocalDateTime endTime = plan.getActualArrivalTime();

        if (startTime == null) {
            startTime = plan.getPlannedDepartureTime();
        }
        if (endTime == null) {
            endTime = plan.getActualArrivalTime() != null ? plan.getActualArrivalTime() : LocalDateTime.now();
        }

        List<ShipStatusHistory> statusHistory = shipStatusService.findHistoryByShipIdAndTimeRange(
                shipId, startTime, endTime);

        StringBuilder delayAnalysis = new StringBuilder();
        StringBuilder delayReason = new StringBuilder();
        List<String> reasons = new ArrayList<>();

        delayAnalysis.append("=== 航次自动分析报告 ===\n");
        delayAnalysis.append("航次编号: ").append(plan.getVoyageNumber()).append("\n");
        delayAnalysis.append("分析时间: ").append(LocalDateTime.now()).append("\n\n");

        delayAnalysis.append("--- 一、航线偏差分析 ---\n");
        RouteAnalysisResult routeResult = analyzeRouteDeviation(plan, statusHistory);
        delayAnalysis.append(routeResult.analysis).append("\n");

        if (routeResult.isDeviated) {
            reasons.add("航线偏离");
        }

        delayAnalysis.append("\n--- 二、航速分析 ---\n");
        SpeedAnalysisResult speedResult = analyzeSpeed(plan, statusHistory);
        delayAnalysis.append(speedResult.analysis).append("\n");

        if (speedResult.hasLowSpeed) {
            reasons.add("航速偏低");
        }

        delayAnalysis.append("\n--- 三、时间偏差分析 ---\n");
        TimeAnalysisResult timeResult = analyzeTimeDeviation(plan);
        delayAnalysis.append(timeResult.analysis).append("\n");

        if (timeResult.isDelayed) {
            reasons.add("时间延误");
        }

        delayAnalysis.append("\n--- 四、航行日志统计 ---\n");
        LogAnalysisResult logResult = analyzeVoyageLogs(plan);
        delayAnalysis.append(logResult.analysis).append("\n");

        delayAnalysis.append("\n=== 分析结束 ===");

        if (!reasons.isEmpty()) {
            delayReason.append("主要影响因素: ").append(String.join(", ", reasons)).append("\n");
            delayReason.append("详细内容请查看延误分析报告");
        } else {
            delayReason.append("航次执行正常，无明显异常因素");
        }

        plan.setDelayAnalysis(delayAnalysis.toString());
        plan.setDelayReason(delayReason.toString());
    }

    private RouteAnalysisResult analyzeRouteDeviation(VoyagePlan plan, List<ShipStatusHistory> statusHistory) {
        RouteAnalysisResult result = new RouteAnalysisResult();
        StringBuilder analysis = new StringBuilder();

        String plannedRoute = plan.getPlannedRoute();
        if (plannedRoute == null || plannedRoute.isEmpty()) {
            plannedRoute = plan.getDeparturePort() + " -> " + plan.getArrivalPort();
        }

        List<RoutePoint> plannedPoints = parseRoute(plannedRoute);

        if (statusHistory == null || statusHistory.isEmpty()) {
            analysis.append("警告: 未获取到该航次期间的船舶位置历史数据\n");
            analysis.append("计划航线: ").append(plannedRoute).append("\n");
            analysis.append("状态: 无法进行航线偏差分析（缺少轨迹数据）\n");
            result.analysis = analysis.toString();
            result.isDeviated = false;
            return result;
        }

        analysis.append("计划航线: ").append(plannedRoute).append("\n");
        analysis.append("实际轨迹点数量: ").append(statusHistory.size()).append("个\n");

        if (plannedPoints.size() >= 2 && !statusHistory.isEmpty()) {
            ShipStatusHistory firstPoint = statusHistory.get(0);
            ShipStatusHistory lastPoint = statusHistory.get(statusHistory.size() - 1);

            analysis.append("起始位置: ").append(firstPoint.getLocation() != null ? firstPoint.getLocation() 
                : formatLatLng(firstPoint.getLatitude(), firstPoint.getLongitude())).append("\n");
            analysis.append("结束位置: ").append(lastPoint.getLocation() != null ? lastPoint.getLocation()
                : formatLatLng(lastPoint.getLatitude(), lastPoint.getLongitude())).append("\n");

            BigDecimal maxDeviation = BigDecimal.ZERO;
            int deviationCount = 0;
            LocalDateTime firstDeviationTime = null;
            LocalDateTime lastDeviationTime = null;

            for (ShipStatusHistory point : statusHistory) {
                if (point.getLatitude() != null && point.getLongitude() != null) {
                    BigDecimal deviation = calculateMinDistanceToRoute(point.getLatitude(), point.getLongitude(), plannedPoints);
                    
                    if (deviation.compareTo(maxDeviation) > 0) {
                        maxDeviation = deviation;
                    }

                    if (deviation.compareTo(ROUTE_DEVIATION_THRESHOLD) > 0) {
                        deviationCount++;
                        if (firstDeviationTime == null) {
                            firstDeviationTime = point.getRecordTime();
                        }
                        lastDeviationTime = point.getRecordTime();
                    }
                }
            }

            analysis.append("最大航线偏离距离: ").append(maxDeviation.setScale(2, RoundingMode.HALF_UP)).append(" 海里\n");
            analysis.append("航线偏离判定阈值: ").append(ROUTE_DEVIATION_THRESHOLD).append(" 海里\n");

            if (deviationCount > 0) {
                analysis.append("航线偏离统计:\n");
                analysis.append("  - 偏离次数: ").append(deviationCount).append(" 个轨迹点\n");
                analysis.append("  - 首次偏离时间: ").append(firstDeviationTime).append("\n");
                analysis.append("  - 末次偏离时间: ").append(lastDeviationTime).append("\n");
                
                if (firstDeviationTime != null && lastDeviationTime != null) {
                    long deviationMinutes = Duration.between(firstDeviationTime, lastDeviationTime).toMinutes();
                    analysis.append("  - 累计偏离时长: ").append(deviationMinutes).append(" 分钟\n");
                }
                
                result.isDeviated = true;
            } else {
                analysis.append("航线偏离情况: 航行期间未发现明显航线偏离\n");
                result.isDeviated = false;
            }
        } else {
            analysis.append("状态: 航线数据不完整，无法进行详细偏差分析\n");
            result.isDeviated = false;
        }

        result.analysis = analysis.toString();
        return result;
    }

    private SpeedAnalysisResult analyzeSpeed(VoyagePlan plan, List<ShipStatusHistory> statusHistory) {
        SpeedAnalysisResult result = new SpeedAnalysisResult();
        StringBuilder analysis = new StringBuilder();

        if (statusHistory == null || statusHistory.isEmpty()) {
            analysis.append("警告: 未获取到该航次期间的船舶位置历史数据\n");
            analysis.append("状态: 无法进行航速分析\n");
            result.analysis = analysis.toString();
            result.hasLowSpeed = false;
            return result;
        }

        List<BigDecimal> validSpeeds = new ArrayList<>();
        BigDecimal minSpeed = null;
        BigDecimal maxSpeed = null;
        BigDecimal totalSpeed = BigDecimal.ZERO;
        int lowSpeedCount = 0;
        LocalDateTime firstLowSpeedTime = null;
        LocalDateTime lastLowSpeedTime = null;

        for (ShipStatusHistory point : statusHistory) {
            if (point.getSpeed() != null && point.getSpeed().compareTo(BigDecimal.ZERO) >= 0) {
                validSpeeds.add(point.getSpeed());
                totalSpeed = totalSpeed.add(point.getSpeed());

                if (minSpeed == null || point.getSpeed().compareTo(minSpeed) < 0) {
                    minSpeed = point.getSpeed();
                }
                if (maxSpeed == null || point.getSpeed().compareTo(maxSpeed) > 0) {
                    maxSpeed = point.getSpeed();
                }

                if (point.getSpeed().compareTo(MIN_SPEED_THRESHOLD) < 0) {
                    lowSpeedCount++;
                    if (firstLowSpeedTime == null) {
                        firstLowSpeedTime = point.getRecordTime();
                    }
                    lastLowSpeedTime = point.getRecordTime();
                }
            }
        }

        if (validSpeeds.isEmpty()) {
            analysis.append("警告: 未获取到有效的航速数据\n");
            analysis.append("状态: 无法进行航速分析\n");
            result.analysis = analysis.toString();
            result.hasLowSpeed = false;
            return result;
        }

        BigDecimal avgSpeed = totalSpeed.divide(BigDecimal.valueOf(validSpeeds.size()), 2, RoundingMode.HALF_UP);

        analysis.append("航速数据统计:\n");
        analysis.append("  - 有效航速记录数: ").append(validSpeeds.size()).append(" 条\n");
        analysis.append("  - 最低航速: ").append(minSpeed.setScale(2, RoundingMode.HALF_UP)).append(" 节\n");
        analysis.append("  - 最高航速: ").append(maxSpeed.setScale(2, RoundingMode.HALF_UP)).append(" 节\n");
        analysis.append("  - 平均航速: ").append(avgSpeed).append(" 节\n");
        analysis.append("  - 低速判定阈值: ").append(MIN_SPEED_THRESHOLD).append(" 节\n");

        if (lowSpeedCount > 0) {
            analysis.append("低速情况统计:\n");
            analysis.append("  - 低速记录数: ").append(lowSpeedCount).append(" 条\n");
            analysis.append("  - 首次低速时间: ").append(firstLowSpeedTime).append("\n");
            analysis.append("  - 末次低速时间: ").append(lastLowSpeedTime).append("\n");
            
            if (firstLowSpeedTime != null && lastLowSpeedTime != null) {
                long lowSpeedMinutes = Duration.between(firstLowSpeedTime, lastLowSpeedTime).toMinutes();
                analysis.append("  - 累计低速时长: ").append(lowSpeedMinutes).append(" 分钟\n");
            }
            
            analysis.append("  - 证据: 最低航速 ").append(minSpeed.setScale(2, RoundingMode.HALF_UP))
                    .append(" 节，低于安全阈值 ").append(MIN_SPEED_THRESHOLD).append(" 节\n");
            
            result.hasLowSpeed = true;
        } else {
            analysis.append("航速状态: 航行期间航速正常，未发现低速情况\n");
            result.hasLowSpeed = false;
        }

        result.minSpeed = minSpeed;
        result.maxSpeed = maxSpeed;
        result.avgSpeed = avgSpeed;
        result.lowSpeedCount = lowSpeedCount;
        result.analysis = analysis.toString();
        return result;
    }

    private TimeAnalysisResult analyzeTimeDeviation(VoyagePlan plan) {
        TimeAnalysisResult result = new TimeAnalysisResult();
        StringBuilder analysis = new StringBuilder();

        analysis.append("计划时间安排:\n");
        if (plan.getPlannedDepartureTime() != null) {
            analysis.append("  - 计划出发时间: ").append(plan.getPlannedDepartureTime()).append("\n");
        }
        if (plan.getPlannedArrivalTime() != null) {
            analysis.append("  - 计划到达时间: ").append(plan.getPlannedArrivalTime()).append("\n");
        }

        analysis.append("\n实际时间记录:\n");
        if (plan.getActualDepartureTime() != null) {
            analysis.append("  - 实际出发时间: ").append(plan.getActualDepartureTime()).append("\n");
        }
        if (plan.getActualArrivalTime() != null) {
            analysis.append("  - 实际到达时间: ").append(plan.getActualArrivalTime()).append("\n");
        }

        if (plan.getPlannedDepartureTime() != null && plan.getActualDepartureTime() != null) {
            Duration departureDiff = Duration.between(plan.getPlannedDepartureTime(), plan.getActualDepartureTime());
            long departureDiffMinutes = departureDiff.toMinutes();
            if (departureDiffMinutes > 0) {
                analysis.append("\n出发延误: ").append(departureDiffMinutes).append(" 分钟\n");
            } else if (departureDiffMinutes < 0) {
                analysis.append("\n出发提前: ").append(Math.abs(departureDiffMinutes)).append(" 分钟\n");
            }
        }

        if (plan.getPlannedArrivalTime() != null && plan.getActualArrivalTime() != null) {
            Duration arrivalDiff = Duration.between(plan.getPlannedArrivalTime(), plan.getActualArrivalTime());
            long arrivalDiffMinutes = arrivalDiff.toMinutes();
            
            if (arrivalDiffMinutes > 0) {
                analysis.append("到达延误: ").append(arrivalDiffMinutes).append(" 分钟 (")
                        .append(plan.getDelayHours()).append(" 小时)\n");
                analysis.append("延误证据:\n");
                analysis.append("  - 计划到达: ").append(plan.getPlannedArrivalTime()).append("\n");
                analysis.append("  - 实际到达: ").append(plan.getActualArrivalTime()).append("\n");
                analysis.append("  - 延误时长: ").append(arrivalDiffMinutes).append(" 分钟\n");
                result.isDelayed = true;
            } else if (arrivalDiffMinutes < 0) {
                analysis.append("到达提前: ").append(Math.abs(arrivalDiffMinutes)).append(" 分钟\n");
                result.isDelayed = false;
            } else {
                analysis.append("到达正点\n");
                result.isDelayed = false;
            }
        }

        if (plan.getPlannedLoadingStartTime() != null || plan.getActualLoadingStartTime() != null) {
            analysis.append("\n装卸货时间统计:\n");
            if (plan.getPlannedLoadingStartTime() != null && plan.getPlannedLoadingEndTime() != null) {
                Duration plannedLoading = Duration.between(plan.getPlannedLoadingStartTime(), plan.getPlannedLoadingEndTime());
                analysis.append("  - 计划装货时长: ").append(plannedLoading.toMinutes()).append(" 分钟\n");
            }
            if (plan.getActualLoadingStartTime() != null && plan.getActualLoadingEndTime() != null) {
                Duration actualLoading = Duration.between(plan.getActualLoadingStartTime(), plan.getActualLoadingEndTime());
                analysis.append("  - 实际装货时长: ").append(actualLoading.toMinutes()).append(" 分钟\n");
            }
        }

        result.analysis = analysis.toString();
        return result;
    }

    private LogAnalysisResult analyzeVoyageLogs(VoyagePlan plan) {
        LogAnalysisResult result = new LogAnalysisResult();
        StringBuilder analysis = new StringBuilder();

        List<VoyageLog> logs = voyageLogRepository.findByVoyageNumber(plan.getVoyageNumber());

        if (logs == null || logs.isEmpty()) {
            analysis.append("该航次暂无航行日志记录\n");
            result.analysis = analysis.toString();
            return result;
        }

        analysis.append("航行日志统计:\n");
        analysis.append("  - 日志总数: ").append(logs.size()).append(" 条\n");

        long weatherEventCount = logs.stream()
                .filter(log -> log.getLogType() != null && 
                    (log.getLogType().contains("天气") || log.getLogType().contains("气象") || 
                     log.getLogType().contains("台风") || log.getLogType().contains("大风")))
                .count();

        long mechanicalEventCount = logs.stream()
                .filter(log -> log.getLogType() != null && 
                    (log.getLogType().contains("机械") || log.getLogType().contains("故障") ||
                     log.getLogType().contains("维修") || log.getLogType().contains("设备")))
                .count();

        if (weatherEventCount > 0) {
            analysis.append("  - 天气相关事件: ").append(weatherEventCount).append(" 条\n");
        }
        if (mechanicalEventCount > 0) {
            analysis.append("  - 机械相关事件: ").append(mechanicalEventCount).append(" 条\n");
        }

        result.analysis = analysis.toString();
        return result;
    }

    private List<RoutePoint> parseRoute(String routeStr) {
        List<RoutePoint> points = new ArrayList<>();
        if (routeStr == null || routeStr.isEmpty()) {
            return points;
        }

        String[] parts = routeStr.split("->|→|,|;");
        for (String part : parts) {
            part = part.trim();
            if (!part.isEmpty()) {
                points.add(new RoutePoint(part));
            }
        }
        return points;
    }

    private String formatLatLng(BigDecimal lat, BigDecimal lng) {
        if (lat == null || lng == null) {
            return "未知位置";
        }
        return String.format("(%.4f, %.4f)", lat.doubleValue(), lng.doubleValue());
    }

    private BigDecimal calculateMinDistanceToRoute(BigDecimal lat, BigDecimal lng, List<RoutePoint> routePoints) {
        if (routePoints == null || routePoints.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal minDistance = new BigDecimal("999999");

        for (int i = 0; i < routePoints.size(); i++) {
            BigDecimal dist = calculateDistance(lat, lng, routePoints.get(i).approxLat, routePoints.get(i).approxLng);
            if (dist.compareTo(minDistance) < 0) {
                minDistance = dist;
            }
        }

        return minDistance;
    }

    private BigDecimal calculateDistance(BigDecimal lat1, BigDecimal lng1, BigDecimal lat2, BigDecimal lng2) {
        if (lat1 == null || lng1 == null || lat2 == null || lng2 == null) {
            return BigDecimal.ZERO;
        }

        final double R = 3440.069;
        double latDiff = Math.toRadians(lat2.subtract(lat1).doubleValue());
        double lngDiff = Math.toRadians(lng2.subtract(lng1).doubleValue());
        double a = Math.sin(latDiff / 2) * Math.sin(latDiff / 2) +
                   Math.cos(Math.toRadians(lat1.doubleValue())) * Math.cos(Math.toRadians(lat2.doubleValue())) *
                   Math.sin(lngDiff / 2) * Math.sin(lngDiff / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return new BigDecimal(R * c).setScale(4, RoundingMode.HALF_UP);
    }

    @Transactional
    public void deleteById(Long id) {
        voyagePlanRepository.deleteById(id);
    }

    private static class RoutePoint {
        String name;
        BigDecimal approxLat;
        BigDecimal approxLng;

        RoutePoint(String name) {
            this.name = name;
            this.approxLat = new BigDecimal("30.0");
            this.approxLng = new BigDecimal("120.0");
        }
    }

    private static class RouteAnalysisResult {
        String analysis;
        boolean isDeviated;
    }

    private static class SpeedAnalysisResult {
        String analysis;
        boolean hasLowSpeed;
        BigDecimal minSpeed;
        BigDecimal maxSpeed;
        BigDecimal avgSpeed;
        int lowSpeedCount;
    }

    private static class TimeAnalysisResult {
        String analysis;
        boolean isDelayed;
    }

    private static class LogAnalysisResult {
        String analysis;
    }
}
