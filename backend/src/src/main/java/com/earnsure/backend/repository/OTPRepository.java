package com.earnsure.backend.repository;

import com.earnsure.backend.model.OTPStore;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OTPRepository extends JpaRepository<OTPStore, String> {
}
