package com.dgms.mineinspection.service;

import com.twilio.Twilio;
import com.twilio.exception.ApiException;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Thin wrapper around the official Twilio Java SDK.
 *
 * Credentials are read ONLY from application.properties (via @Value) — never
 * hardcoded here. If notification.sms.enabled is false, or credentials are
 * still placeholders, sendSms() short-circuits and returns a clear "disabled"
 * result instead of attempting a real API call.
 */
@Service
public class TwilioService {

    private static final Logger log = LoggerFactory.getLogger(TwilioService.class);

    @Value("${twilio.accountSid:YOUR_ACCOUNT_SID}")
    private String accountSid;

    @Value("${twilio.authToken:YOUR_AUTH_TOKEN}")
    private String authToken;

    @Value("${twilio.phoneNumber:YOUR_TWILIO_PHONE}")
    private String fromNumber;

    @Value("${twilio.alertRecipient:YOUR_VERIFIED_MOBILE_NUMBER}")
    private String defaultRecipient;

    @Value("${notification.sms.enabled:false}")
    private boolean enabled;

    private boolean twilioInitialized = false;

    @PostConstruct
    public void init() {
        if (enabled && isConfigured()) {
            try {
                Twilio.init(accountSid, authToken);
                twilioInitialized = true;
                log.info("[Twilio] Initialized successfully. From number: {}", fromNumber);
            } catch (Exception e) {
                twilioInitialized = false;
                log.error("[Twilio] Failed to initialize Twilio SDK: {}", e.getMessage());
            }
        } else {
            log.warn("[Twilio] SMS notifications disabled (notification.sms.enabled={}, configured={}). " +
                    "Set notification.sms.enabled=true and fill in real credentials in application.properties to enable.", enabled, isConfigured());
        }
    }

    private boolean isConfigured() {
        return accountSid != null && !accountSid.startsWith("YOUR_")
                && authToken != null && !authToken.startsWith("YOUR_")
                && fromNumber != null && !fromNumber.startsWith("YOUR_");
    }

    public static class SmsResult {
        public final boolean success;
        public final String detail; // message SID on success, error message on failure

        public SmsResult(boolean success, String detail) {
            this.success = success;
            this.detail = detail;
        }
    }

    /**
     * Sends an SMS to the configured alert recipient. Never throws — any failure
     * (network, auth, unverified number, etc.) is caught, logged, and returned as
     * a failed SmsResult so the caller (NotificationService) can record it without
     * crashing the inspection-submission flow.
     */
    public SmsResult sendSms(String body) {
        return sendSms(body, defaultRecipient);
    }

    public SmsResult sendSms(String body, String toNumber) {
        if (!enabled) {
            log.info("[Twilio] SMS not sent (notification.sms.enabled=false). Would have sent: {}", oneLine(body));
            return new SmsResult(false, "disabled (notification.sms.enabled=false)");
        }
        if (!isConfigured()) {
            log.warn("[Twilio] SMS not sent — credentials still contain placeholder values in application.properties.");
            return new SmsResult(false, "not configured (placeholder credentials in application.properties)");
        }
        if (!twilioInitialized) {
            log.warn("[Twilio] SMS not sent — Twilio SDK failed to initialize at startup.");
            return new SmsResult(false, "Twilio SDK not initialized (see startup logs)");
        }
        if (toNumber == null || toNumber.isBlank() || toNumber.startsWith("YOUR_")) {
            log.warn("[Twilio] SMS not sent — no valid recipient number configured (twilio.alertRecipient).");
            return new SmsResult(false, "no valid recipient number configured");
        }
        try {
            Message message = Message.creator(
                    new PhoneNumber(toNumber),
                    new PhoneNumber(fromNumber),
                    body
            ).create();
            log.info("[Twilio] SMS sent successfully. SID={}, to={}", message.getSid(), toNumber);
            return new SmsResult(true, message.getSid());
        } catch (ApiException e) {
            log.error("[Twilio] SMS send failed (Twilio API error): {}", e.getMessage());
            return new SmsResult(false, "Twilio API error: " + e.getMessage());
        } catch (Exception e) {
            log.error("[Twilio] SMS send failed (unexpected error): {}", e.getMessage());
            return new SmsResult(false, "unexpected error: " + e.getMessage());
        }
    }

    private String oneLine(String s) {
        return s == null ? "" : s.replace("\n", " | ");
    }
}
