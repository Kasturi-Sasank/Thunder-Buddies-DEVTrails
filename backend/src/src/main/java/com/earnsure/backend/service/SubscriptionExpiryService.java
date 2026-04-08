package com.earnsure.backend.service;

import com.earnsure.backend.model.Subscription;
import com.earnsure.backend.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubscriptionExpiryService {

    private final SubscriptionRepository subscriptionRepository;
    private final NotificationService notificationService;

    // Cron runs at 00:00 every day
    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void runExpiryWorker() {
        log.info("Starting Daily Lifecycle Worker for Worker Policies...");
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime tomorrow = now.plusDays(1);

        // Find subscriptions expiring in precisely 24 hours
        List<Subscription> expiringSoon = subscriptionRepository.findAll()
                .stream()
                .filter(s -> s.getStatus() == Subscription.Status.ACTIVE)
                .filter(s -> s.getEndDate().isBefore(tomorrow) && s.getEndDate().isAfter(now))
                .toList();

        for (Subscription sub : expiringSoon) {
            notificationService.sendSubscriptionEndingAlert(sub.getUser().getEmail(), sub.getZone().getName());
            log.info("RENEWAL REMINDER triggered for user: {}", sub.getUser().getPhoneNumber());
        }

        // Auto-expire those past end date
        List<Subscription> expired = subscriptionRepository.findAll()
                .stream()
                .filter(s -> s.getStatus() == Subscription.Status.ACTIVE)
                .filter(s -> s.getEndDate().isBefore(now))
                .toList();

        for (Subscription sub : expired) {
            sub.setStatus(Subscription.Status.EXPIRED);
            subscriptionRepository.save(sub);
            log.info("Policy EXPIRED: Subscription {} for user {}.", sub.getId(), sub.getUser().getPhoneNumber());
        }
    }
}
