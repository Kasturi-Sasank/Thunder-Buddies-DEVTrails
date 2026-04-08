package com.earnsure.backend.controller;

import com.earnsure.backend.dto.SubscriptionPlan;
import com.earnsure.backend.model.Subscription;
import com.earnsure.backend.repository.SubscriptionRepository;
import com.earnsure.backend.repository.UserRepository;
import com.earnsure.backend.service.SubscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;
    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;

    @GetMapping("/plans")
    public ResponseEntity<List<SubscriptionPlan>> getPlans(@RequestParam(defaultValue = "HYD_SOUTH") String zoneId) {
        return ResponseEntity.ok(subscriptionService.getPlansForZone(zoneId));
    }

    @GetMapping("/active")
    public ResponseEntity<List<Subscription>> getActiveSubscriptions(Authentication authentication) {
        return userRepository.findByPhoneNumber(authentication.getName())
                .map(user -> ResponseEntity.ok(subscriptionRepository.findByUserAndStatus(user, Subscription.Status.ACTIVE)))
                .orElse(ResponseEntity.notFound().build());
    }
}
