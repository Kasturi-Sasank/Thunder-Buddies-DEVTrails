package com.earnsure.backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final JavaMailSender mailSender;

    @Async
    public void sendEmail(String to, String subject, String body) {
        log.info("Sending asymmetric email operation to: {}", to);
        if (to == null || to.isEmpty()) {
            log.warn("Recipient email is empty. Skipping notification.");
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("service-noreply@earnsure.com");
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("Email transmission SUCCESSFUL for target: {}", to);
        } catch (Exception e) {
            log.error("Failed to transmit email to {}: {}", to, e.getMessage());
        }
    }

    public void sendSubscriptionEndingAlert(String email, String zone) {
        String subject = "Action Required: Your EarnSure protection is expiring!";
        String body = String.format("Your EarnSure protection in %s expires in 24 hours. Renew now to stay protected.", zone);
        sendEmail(email, subject, body);
    }

    public void sendParametricTriggerAlert(String email, String amount) {
        String subject = "Severe Weather Detected: Release Your Payout!";
        String body = String.format("Extreme rain/heat detected! Upload your Swiggy/Zomato screen within 30 mins to release your %s payout.", amount);
        sendEmail(email, subject, body);
    }
}
