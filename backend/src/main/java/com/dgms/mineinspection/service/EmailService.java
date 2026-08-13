package com.dgms.mineinspection.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Sends alert emails via Spring's JavaMailSender (JavaMail underneath).
 * Configuration lives entirely in application.properties (spring.mail.* +
 * notification.email.*) — nothing is hardcoded here. Failures are logged,
 * never thrown, so a misconfigured mail server can't crash inspection submission.
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${notification.email.enabled:false}")
    private boolean enabled;

    @Value("${notification.email.recipient:YOUR_ALERT_EMAIL_ADDRESS}")
    private String recipient;

    @Value("${notification.email.from:YOUR_EMAIL_ADDRESS}")
    private String fromAddress;

    public static class EmailResult {
        public final boolean success;
        public final String detail;

        public EmailResult(boolean success, String detail) {
            this.success = success;
            this.detail = detail;
        }
    }

    public EmailResult sendAlertEmail(String subject, String body) {
        if (!enabled) {
            log.info("[Email] Email not sent (notification.email.enabled=false). Would have sent subject: {}", subject);
            return new EmailResult(false, "disabled (notification.email.enabled=false)");
        }
        if (mailSender == null) {
            log.warn("[Email] JavaMailSender bean not available — check spring.mail.* configuration.");
            return new EmailResult(false, "mail sender not configured");
        }
        if (recipient == null || recipient.isBlank() || recipient.startsWith("YOUR_")) {
            log.warn("[Email] Email not sent — no valid recipient configured (notification.email.recipient).");
            return new EmailResult(false, "no valid recipient configured");
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(recipient);
            if (fromAddress != null && !fromAddress.startsWith("YOUR_")) message.setFrom(fromAddress);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("[Email] Alert email sent successfully to {}", recipient);
            return new EmailResult(true, "sent to " + recipient);
        } catch (Exception e) {
            log.error("[Email] Failed to send alert email: {}", e.getMessage());
            return new EmailResult(false, "error: " + e.getMessage());
        }
    }
}
