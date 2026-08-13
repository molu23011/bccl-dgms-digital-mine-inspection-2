package com.dgms.mineinspection.service;

import com.dgms.mineinspection.entity.HazardReport;
import com.dgms.mineinspection.entity.Inspection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;

/**
 * Orchestrates critical-hazard notifications: formats the alert message per the
 * required SMS format, sends via TwilioService (SMS) and EmailService (email),
 * and returns a combined result so the caller can record real delivery status
 * on the HazardReport entity (surfaced in the Notification Center).
 */
@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private static final DateTimeFormatter TS_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm:ss");

    private final TwilioService twilioService;
    private final EmailService emailService;

    public NotificationService(TwilioService twilioService, EmailService emailService) {
        this.twilioService = twilioService;
        this.emailService = emailService;
    }

    public static class NotificationResult {
        public String smsStatus;
        public String emailStatus;
        public boolean anySucceeded;
    }

    public NotificationResult notifyCriticalHazard(Inspection inspection, HazardReport hazard) {
        String message = formatSmsMessage(inspection, hazard);
        log.info("[Notification] Critical hazard detected — attempting SMS + Email for inspection {} (mine={}, module={}, item={})",
                inspection.getId(), inspection.getMine().getName(), hazard.getModuleId(), hazard.getItemId());

        NotificationResult result = new NotificationResult();

        TwilioService.SmsResult smsResult = twilioService.sendSms(message);
        result.smsStatus = smsResult.success ? "SMS sent (SID " + smsResult.detail + ")" : "SMS not sent (" + smsResult.detail + ")";
        log.info("[Notification] SMS attempt result: {}", result.smsStatus);

        String subject = "🚨 BCCL DGMS ALERT — Critical Hazard at " + inspection.getMine().getName();
        EmailService.EmailResult emailResult = emailService.sendAlertEmail(subject, message);
        result.emailStatus = emailResult.success ? "Email sent (" + emailResult.detail + ")" : "Email not sent (" + emailResult.detail + ")";
        log.info("[Notification] Email attempt result: {}", result.emailStatus);

        result.anySucceeded = smsResult.success || emailResult.success;
        return result;
    }

    private String formatSmsMessage(Inspection inspection, HazardReport hazard) {
        return "🚨 BCCL DGMS ALERT\n" +
                "Mine:\n" + inspection.getMine().getName() + "\n" +
                "Inspector:\n" + inspection.getInspector() + "\n" +
                "Risk Score:\n" + inspection.getRiskScore() + "/100\n" +
                "Critical Hazard:\n" + hazard.getModuleId() + (hazard.getItemId() != null ? " — " + hazard.getItemId() : "") + "\n" +
                "Time:\n" + inspection.getTimestamp().format(TS_FORMAT) + "\n\n" +
                "Immediate action required.";
    }
}
