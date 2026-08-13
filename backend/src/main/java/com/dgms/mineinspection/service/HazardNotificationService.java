package com.dgms.mineinspection.service;

import com.dgms.mineinspection.entity.HazardReport;
import com.dgms.mineinspection.entity.Inspection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Notifies officials when a critical hazard is auto-generated.
 *
 * Phase 3: now wired to real SMS (Twilio) and Email (JavaMail) via
 * NotificationService, instead of the earlier logging-only stub. The method
 * signature is unchanged, so InspectionService's call site (and therefore the
 * whole POST /api/inspections flow) needed no changes at all.
 *
 * Both SMS and Email are safe-by-default: if notification.sms.enabled /
 * notification.email.enabled are false (or credentials are still placeholders),
 * this logs a clear "not sent" reason and moves on — it never throws, so a
 * misconfigured or absent Twilio/SMTP setup can never crash inspection submission.
 */
@Service
public class HazardNotificationService {

    private static final Logger log = LoggerFactory.getLogger(HazardNotificationService.class);

    private final NotificationService notificationService;

    public HazardNotificationService(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    public void notifyOfficials(Inspection inspection, HazardReport hazard) {
        try {
            log.warn("[HAZARD ALERT] Mine={} Module={} Item={} Severity={} Inspector={} — notifying officials now.",
                    inspection.getMine().getName(), hazard.getModuleId(), hazard.getItemId(),
                    hazard.getSeverity(), inspection.getInspector());

            NotificationService.NotificationResult result = notificationService.notifyCriticalHazard(inspection, hazard);

            hazard.setOfficialsNotified(result.anySucceeded);
            hazard.setNotificationStatus(result.smsStatus + " | " + result.emailStatus);
        } catch (Exception e) {
            // Defensive catch-all: even if NotificationService itself throws unexpectedly,
            // this must never propagate and break inspection submission.
            log.error("[HAZARD ALERT] Unexpected error while notifying officials: {}", e.getMessage());
            hazard.setOfficialsNotified(false);
            hazard.setNotificationStatus("failed: " + e.getMessage());
        }
    }
}

