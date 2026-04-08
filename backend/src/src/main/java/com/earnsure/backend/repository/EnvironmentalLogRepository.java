package com.earnsure.backend.repository;

import com.earnsure.backend.model.EnvironmentalLog;
import com.earnsure.backend.model.Zone;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface EnvironmentalLogRepository extends JpaRepository<EnvironmentalLog, UUID> {
    List<EnvironmentalLog> findByZoneAndIsTriggerEventTrueOrderByRecordedAtDesc(Zone zone);
}
