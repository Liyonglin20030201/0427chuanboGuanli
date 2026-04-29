package com.ship.management.service;

import com.ship.management.entity.InspectionDefect;
import com.ship.management.entity.NotificationLog;
import com.ship.management.entity.Ship;
import com.ship.management.repository.InspectionDefectRepository;
import com.ship.management.repository.NotificationLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class WebSocketNotificationService {

    private static final Logger logger = LoggerFactory.getLogger(WebSocketNotificationService.class);

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private InspectionDefectRepository defectRepository;

    @Autowired
    private NotificationLogRepository notificationLogRepository;

    public void sendNotification(String destination, Object payload) {
        try {
            messagingTemplate.convertAndSend(destination, payload);
            logger.info("WebSocket消息已发送到: {}", destination);
        } catch (Exception e) {
            logger.error("WebSocket消息发送失败: ", e);
        }
    }

    public void sendToUser(String userId, String destination, Object payload) {
        try {
            messagingTemplate.convertAndSendToUser(userId, destination, payload);
            logger.info("WebSocket消息已发送到用户: {} 目的地: {}", userId, destination);
        } catch (Exception e) {
            logger.error("WebSocket消息发送失败: ", e);
        }
    }

    public void sendDefectReminder(InspectionDefect defect, String reminderType) {
        try {
            Ship ship = defect.getShip();
            String shipName = ship != null ? ship.getShipName() : "未知船舶";

            String title = "";
            String message = "";
            String level = "";

            if ("3_DAYS_BEFORE".equals(reminderType)) {
                title = "缺陷整改即将到期提醒";
                message = String.format("船舶[%s]的缺陷[%s]整改期限还有3天，请及时处理！", 
                    shipName, defect.getDefectCode());
                level = "WARNING";
            } else if ("TODAY".equals(reminderType)) {
                title = "缺陷整改到期提醒";
                message = String.format("船舶[%s]的缺陷[%s]整改期限已到，请立即处理！", 
                    shipName, defect.getDefectCode());
                level = "DANGER";
            } else if ("OVERDUE".equals(reminderType)) {
                title = "缺陷整改超期警告";
                message = String.format("船舶[%s]的缺陷[%s]整改已超期，超期%d天！", 
                    shipName, defect.getDefectCode(), Math.abs(defect.getDaysRemaining()));
                level = "DANGER";
            }

            Map<String, Object> notification = new HashMap<>();
            notification.put("id", System.currentTimeMillis());
            notification.put("type", "DEFECT_REMINDER");
            notification.put("title", title);
            notification.put("message", message);
            notification.put("level", level);
            notification.put("reminderType", reminderType);
            notification.put("defectId", defect.getId());
            notification.put("defectCode", defect.getDefectCode());
            notification.put("defectSeverity", defect.getDefectSeverity());
            notification.put("defectDescription", defect.getDefectDescription());
            notification.put("rectificationDeadline", defect.getRectificationDeadline());
            notification.put("daysRemaining", defect.getDaysRemaining());
            notification.put("shipId", ship != null ? ship.getId() : null);
            notification.put("shipName", shipName);
            notification.put("timestamp", LocalDateTime.now().toString());
            notification.put("read", false);

            sendNotification("/topic/defect-reminders", notification);
            sendNotification("/topic/notifications", notification);

            saveNotificationLog(defect, title, message, level, reminderType);

            logger.info("缺陷整改提醒已发送: 缺陷编号={}, 提醒类型={}", defect.getDefectCode(), reminderType);
        } catch (Exception e) {
            logger.error("发送缺陷整改提醒失败: ", e);
        }
    }

    private void saveNotificationLog(InspectionDefect defect, String title, String message, 
            String level, String reminderType) {
        try {
            NotificationLog log = new NotificationLog();
            log.setNotificationType("DEFECT_REMINDER");
            log.setNotificationTitle(title);
            log.setNotificationMessage(message);
            log.setRelatedType("DEFECT");
            log.setRelatedId(defect.getId());
            log.setRelatedCode(defect.getDefectCode());
            log.setRelatedName(defect.getDefectDescription());
            
            if (defect.getShip() != null) {
                log.setShipId(defect.getShip().getId());
                log.setShipName(defect.getShip().getShipName());
            }
            
            log.setReminderLevel(level);
            log.setIsRead(false);
            log.setIsSent(true);
            log.setSentTime(LocalDateTime.now());
            log.setDescription("提醒类型: " + reminderType);

            notificationLogRepository.save(log);
        } catch (Exception e) {
            logger.error("保存通知日志失败: ", e);
        }
    }

    public void sendCertificateReminder(String certificateName, String shipName, 
            LocalDate expiryDate, long daysRemaining, String reminderType) {
        try {
            String title = "";
            String message = "";
            String level = "";

            if ("30_DAYS_BEFORE".equals(reminderType)) {
                title = "证书即将过期提醒";
                message = String.format("船舶[%s]的证书[%s]还有%d天过期，请及时办理续期！", 
                    shipName, certificateName, daysRemaining);
                level = "WARNING";
            } else if ("7_DAYS_BEFORE".equals(reminderType)) {
                title = "证书即将过期警告";
                message = String.format("船舶[%s]的证书[%s]还有%d天过期，请立即办理续期！", 
                    shipName, certificateName, daysRemaining);
                level = "DANGER";
            } else if ("EXPIRED".equals(reminderType)) {
                title = "证书已过期警告";
                message = String.format("船舶[%s]的证书[%s]已过期%d天，请立即处理！", 
                    shipName, certificateName, Math.abs(daysRemaining));
                level = "DANGER";
            }

            Map<String, Object> notification = new HashMap<>();
            notification.put("id", System.currentTimeMillis());
            notification.put("type", "CERTIFICATE_REMINDER");
            notification.put("title", title);
            notification.put("message", message);
            notification.put("level", level);
            notification.put("certificateName", certificateName);
            notification.put("shipName", shipName);
            notification.put("expiryDate", expiryDate);
            notification.put("daysRemaining", daysRemaining);
            notification.put("timestamp", LocalDateTime.now().toString());
            notification.put("read", false);

            sendNotification("/topic/certificate-reminders", notification);
            sendNotification("/topic/notifications", notification);

            logger.info("证书过期提醒已发送: 证书={}, 船舶={}", certificateName, shipName);
        } catch (Exception e) {
            logger.error("发送证书过期提醒失败: ", e);
        }
    }

    public void sendGeneralNotification(String title, String message, String type, String level) {
        try {
            Map<String, Object> notification = new HashMap<>();
            notification.put("id", System.currentTimeMillis());
            notification.put("type", type);
            notification.put("title", title);
            notification.put("message", message);
            notification.put("level", level);
            notification.put("timestamp", LocalDateTime.now().toString());
            notification.put("read", false);

            sendNotification("/topic/notifications", notification);
            logger.info("通用通知已发送: 标题={}", title);
        } catch (Exception e) {
            logger.error("发送通用通知失败: ", e);
        }
    }
}
