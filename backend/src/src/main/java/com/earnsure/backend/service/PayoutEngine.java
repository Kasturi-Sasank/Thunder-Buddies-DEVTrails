package com.earnsure.backend.service;

import com.earnsure.backend.model.*;
import com.earnsure.backend.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PayoutEngine {

    private final SubscriptionRepository subscriptionRepository;
    private final ActiveShiftRepository shiftRepository;
    private final EnvironmentalLogRepository logRepository;
    private final PayoutRepository payoutRepository;
    private final NotificationService notificationService;

    @Transactional
    public void initiateSmartContracts(String zoneId, UUID logId) {
        log.info("Oracle Trigger: Initiating smart contracts for Zone {} based on Log {}", zoneId, logId);
        
        EnvironmentalLog logEntry = logRepository.findById(logId)
                .orElseThrow(() -> new RuntimeException("Audit record for logId " + logId + " not found."));

        // 1. Filter ACTIVE subscriptions in this Zone
        List<Subscription> activeSubscriptions = subscriptionRepository.findAll()
                .stream()
                .filter(s -> s.getStatus() == Subscription.Status.ACTIVE)
                .filter(s -> s.getZone().getId().equals(zoneId))
                .toList();

        for (Subscription sub : activeSubscriptions) {
            // 2. Cross-verify user shift status for zone presence
            shiftRepository.findByUserAndIsActiveTrue(sub.getUser()).ifPresent(shift -> {
                if (shift.getZone().getId().equals(zoneId)) {
                    log.info("ELGIBILITY CONFIRMED for User {}. Initializing claim payout workflow.", sub.getUser().getPhoneNumber());
                    
                    // 3. Persistent Payout record as PENDING_PROOF
                    Payout payout = Payout.builder()
                            .subscription(sub)
                            .environmentalLog(logEntry)
                            .amount(sub.getCoverageAmount())
                            .status(Payout.Status.PENDING_PROOF)
                            .build();

                    payoutRepository.save(payout);

                    // 4. Alert user via JavaMail (Async)
                    notificationService.sendParametricTriggerAlert(
                        sub.getUser().getEmail(), 
                        "₹" + sub.getCoverageAmount()
                    );
                }
            });
        }
    }

    @Transactional
    public void verifyClaim(UUID payoutId, boolean isValid, double confidence) {
        Payout payout = payoutRepository.findById(payoutId)
                .orElseThrow(() -> new RuntimeException("Claim record for payoutId " + payoutId + " not found."));

        if (isValid) {
            payout.setStatus(Payout.Status.SUCCESS);
            payout.setAiConfidenceScore(confidence);
            payoutRepository.save(payout);
            log.info("Claim finalized. Payout {} SETTLED for amount ₹{}", payoutId, payout.getAmount());
        } else {
            payout.setStatus(Payout.Status.FAILED);
            payout.setAiConfidenceScore(confidence);
            payoutRepository.save(payout);
            log.warn("Claim finalized. Payout {} REJECTED by AI logic based on proof validation.", payoutId);
        }
    }
}
