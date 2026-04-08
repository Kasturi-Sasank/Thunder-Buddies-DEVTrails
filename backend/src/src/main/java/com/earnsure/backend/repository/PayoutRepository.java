package com.earnsure.backend.repository;

import com.earnsure.backend.model.Payout;
import com.earnsure.backend.model.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface PayoutRepository extends JpaRepository<Payout, UUID> {
    List<Payout> findBySubscriptionOrderByCreatedAtDesc(Subscription subscription);
}
