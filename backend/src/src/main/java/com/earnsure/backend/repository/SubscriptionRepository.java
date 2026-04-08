package com.earnsure.backend.repository;

import com.earnsure.backend.model.Subscription;
import com.earnsure.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface SubscriptionRepository extends JpaRepository<Subscription, UUID> {
    List<Subscription> findByUserAndStatus(User user, Subscription.Status status);
}
