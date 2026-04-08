package com.earnsure.backend.service;

import com.earnsure.backend.dto.SubscriptionPlan;
import com.earnsure.backend.model.Subscription;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubscriptionService {

    private final RestTemplate restTemplate;

    @Value("${ai.service.url}${ai.service.pricing}")
    private String pythonServiceUrl;

    public List<SubscriptionPlan> getPlansForZone(String zoneId) {
        log.info("Generating dynamic pricing for Zone: {}", zoneId);
        
        double multiplier = 1.0;
        try {
            // AI-Powered Risk Multiplier via Python FastAPI
            String url = pythonServiceUrl + "?zone=" + zoneId;
            JsonNode response = restTemplate.getForObject(url, JsonNode.class);
            if (response != null && response.has("multiplier")) {
                multiplier = response.get("multiplier").asDouble();
                log.info("AI Multiplier for {}: {}", zoneId, multiplier);
            }
        } catch (Exception e) {
            log.warn("AI service unreachable for risk pricing. Defaulting to 1.0x baseline.");
        }

        List<SubscriptionPlan> plans = new ArrayList<>();
        
        // BASIC Plan (₹75 base)
        plans.add(SubscriptionPlan.builder()
                .tier(Subscription.Tier.BASIC)
                .name("Saver Cover")
                .basePremium(new BigDecimal(75))
                .dynamicPremium(new BigDecimal(75 * multiplier))
                .coverageAmount(new BigDecimal(500))
                .description("Economic protection for light delivery shifts.")
                .build());

        // STANDARD Plan (₹100 base)
        plans.add(SubscriptionPlan.builder()
                .tier(Subscription.Tier.STD)
                .name("Growth Shield")
                .basePremium(new BigDecimal(100))
                .dynamicPremium(new BigDecimal(100 * multiplier))
                .coverageAmount(new BigDecimal(1200))
                .description("Optimized for regular full-time delivery partners.")
                .build());

        // PREMIUM Plan (₹125 base)
        plans.add(SubscriptionPlan.builder()
                .tier(Subscription.Tier.PREM)
                .name("Elite Safeguard")
                .basePremium(new BigDecimal(125))
                .dynamicPremium(new BigDecimal(125 * multiplier))
                .coverageAmount(new BigDecimal(2500))
                .description("Maximum income protection for high-frequency work.")
                .build());

        return plans;
    }
}
