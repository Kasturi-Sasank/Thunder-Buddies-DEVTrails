package com.earnsure.backend.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "otp_store")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OTPStore {

    @Id
    @Column(nullable = false)
    private String phoneNumber;

    @Column(nullable = false)
    private String otpHash;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(this.expiresAt);
    }
}
