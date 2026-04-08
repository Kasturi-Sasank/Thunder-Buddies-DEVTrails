package com.earnsure.backend.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "environmental_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EnvironmentalLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "zone_id", nullable = false)
    private Zone zone;

    @Column(nullable = false)
    private String weatherCondition; // e.g. "RAINING"

    @Column(nullable = false)
    private Double intensity; // e.g. 7.5 (mm/hr)

    @Column(nullable = false)
    private Boolean isTriggerEvent; // TRUE if it meets the criteria (>5mm/hr)

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime recordedAt;
}
