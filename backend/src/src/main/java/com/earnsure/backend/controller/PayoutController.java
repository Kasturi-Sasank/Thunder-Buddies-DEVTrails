package com.earnsure.backend.controller;

import com.earnsure.backend.dto.ClaimVerificationRequest;
import com.earnsure.backend.model.Payout;
import com.earnsure.backend.model.Subscription;
import com.earnsure.backend.repository.PayoutRepository;
import com.earnsure.backend.repository.UserRepository;
import com.earnsure.backend.repository.SubscriptionRepository;
import com.earnsure.backend.service.PayoutEngine;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/payouts")
@RequiredArgsConstructor
public class PayoutController {

    private final PayoutEngine payoutEngine;
    private final PayoutRepository payoutRepository;
    private final UserRepository userRepository;
    private final SubscriptionRepository subscriptionRepository;

    @PostMapping("/verify-claim")
    public ResponseEntity<String> verifyClaim(@RequestBody ClaimVerificationRequest request) {
        // This is typically called by the AI microservice or admin dashboard verification trigger
        payoutEngine.verifyClaim(request.getPayoutId(), request.isValid(), request.getConfidence());
        return ResponseEntity.ok("Claim verified. Status updated for payoutId: " + request.getPayoutId());
    }

    @GetMapping("/history")
    public ResponseEntity<List<Payout>> getPayoutHistory(Authentication authentication) {
        return userRepository.findByPhoneNumber(authentication.getName())
                .map(user -> {
                    List<Subscription> subs = subscriptionRepository.findByUserAndStatus(user, Subscription.Status.ACTIVE);
                    // Add expired too for history
                    subs.addAll(subscriptionRepository.findByUserAndStatus(user, Subscription.Status.EXPIRED));
                    
                    List<Payout> allPayouts = subs.stream()
                            .flatMap(s -> payoutRepository.findBySubscriptionOrderByCreatedAtDesc(s).stream())
                            .collect(Collectors.toList());
                    
                    return ResponseEntity.ok(allPayouts);
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
