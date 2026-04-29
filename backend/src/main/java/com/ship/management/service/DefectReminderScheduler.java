package com.ship.management.service;

import com.ship.management.entity.InspectionDefect;
import com.ship.management.repository.InspectionDefectRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class DefectReminderScheduler {

    private static final Logger logger = LoggerFactory.getLogger(DefectReminderScheduler.class);

    @Autowired
    private InspectionDefectRepository defectRepository;

    @Autowired
    private WebSocketNotificationService notificationService;

    private Set<Long> reminded3Days = new HashSet<>();
    private Set<Long> remindedToday = new HashSet<>();
    private Set<Long> remindedOverdue = new HashSet<>();

    @PostConstruct
    public void init() {
        logger.info("缺陷整改提醒定时任务初始化完成");
    }

    @Scheduled(cron = "0 0 9 * * ?")
    public void checkDefectDeadlines() {
        logger.info("开始执行缺陷整改到期检查任务...");
        
        LocalDate today = LocalDate.now();
        LocalDate threeDaysLater = today.plusDays(3);

        try {
            check3DaysBefore(threeDaysLater);
            checkTodayDeadline(today);
            checkOverdue(today);
        } catch (Exception e) {
            logger.error("缺陷整改到期检查任务执行失败: ", e);
        }

        logger.info("缺陷整改到期检查任务执行完成");
    }

    private void check3DaysBefore(LocalDate threeDaysLater) {
        logger.info("检查3天后到期的缺陷...");
        
        List<InspectionDefect> defects = defectRepository.findUpcomingDeadlines(3);
        
        for (InspectionDefect defect : defects) {
            if (defect.getRectificationDeadline() == null) {
                continue;
            }
            
            if (!"COMPLETED".equals(defect.getStatus()) && !"VERIFIED".equals(defect.getStatus())) {
                if (defect.getRectificationDeadline().equals(threeDaysLater)) {
                    if (!reminded3Days.contains(defect.getId())) {
                        logger.info("发现3天后到期的缺陷: 编号={}, 描述={}", 
                            defect.getDefectCode(), defect.getDefectDescription());
                        notificationService.sendDefectReminder(defect, "3_DAYS_BEFORE");
                        reminded3Days.add(defect.getId());
                    }
                }
            }
        }
    }

    private void checkTodayDeadline(LocalDate today) {
        logger.info("检查今天到期的缺陷...");
        
        List<InspectionDefect> defects = defectRepository.findUpcomingDeadlines(1);
        
        for (InspectionDefect defect : defects) {
            if (defect.getRectificationDeadline() == null) {
                continue;
            }
            
            if (!"COMPLETED".equals(defect.getStatus()) && !"VERIFIED".equals(defect.getStatus())) {
                if (defect.getRectificationDeadline().equals(today)) {
                    if (!remindedToday.contains(defect.getId())) {
                        logger.info("发现今天到期的缺陷: 编号={}, 描述={}", 
                            defect.getDefectCode(), defect.getDefectDescription());
                        notificationService.sendDefectReminder(defect, "TODAY");
                        remindedToday.add(defect.getId());
                    }
                }
            }
        }
    }

    private void checkOverdue(LocalDate today) {
        logger.info("检查已超期的缺陷...");
        
        List<InspectionDefect> overdueDefects = defectRepository.findByIsOverdueTrueOrderByRectificationDeadlineAsc();
        
        for (InspectionDefect defect : overdueDefects) {
            if (defect.getRectificationDeadline() == null) {
                continue;
            }
            
            if (!"COMPLETED".equals(defect.getStatus()) && !"VERIFIED".equals(defect.getStatus())) {
                if (defect.getRectificationDeadline().isBefore(today)) {
                    if (!remindedOverdue.contains(defect.getId())) {
                        logger.info("发现已超期的缺陷: 编号={}, 描述={}, 超期{}天", 
                            defect.getDefectCode(), defect.getDefectDescription(), 
                            Math.abs(defect.getDaysRemaining()));
                        notificationService.sendDefectReminder(defect, "OVERDUE");
                        remindedOverdue.add(defect.getId());
                    }
                }
            }
        }
    }

    public void clearRemindedCache(Long defectId) {
        reminded3Days.remove(defectId);
        remindedToday.remove(defectId);
        remindedOverdue.remove(defectId);
        logger.info("清除缺陷提醒缓存: 缺陷ID={}", defectId);
    }

    public void testSendReminder(Long defectId) {
        logger.info("手动测试发送缺陷提醒: 缺陷ID={}", defectId);
        
        InspectionDefect defect = defectRepository.findById(defectId).orElse(null);
        if (defect != null) {
            notificationService.sendDefectReminder(defect, "TODAY");
        }
    }
}
