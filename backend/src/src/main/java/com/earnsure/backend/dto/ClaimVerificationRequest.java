package com.earnsure.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClaimVerificationRequest {
    private UUID payoutId;
    private boolean isValid;
    private double confidence;
}
