package com.earnsure.backend.repository;

import com.earnsure.backend.model.ActiveShift;
import com.earnsure.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface ActiveShiftRepository extends JpaRepository<ActiveShift, UUID> {
    Optional<ActiveShift> findByUserAndIsActiveTrue(User user);
}
