package com.earnsure.backend.dto;

import com.earnsure.backend.model.Subscription;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SubscriptionPlan {
    private Subscription.Tier tier;
    private String name;
    private BigDecimal basePremium;
    private BigDecimal dynamicPremium;
    private BigDecimal coverageAmount;
    private String description;
}
