package com.earnsure.backend.controller;

import com.earnsure.backend.model.ActiveShift;
import com.earnsure.backend.model.Zone;
import com.earnsure.backend.repository.ActiveShiftRepository;
import com.earnsure.backend.repository.UserRepository;
import com.earnsure.backend.repository.ZoneRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/shifts")
@RequiredArgsConstructor
public class ShiftController {

    private final ActiveShiftRepository shiftRepository;
    private final UserRepository userRepository;
    private final ZoneRepository zoneRepository;

    @PostMapping("/start")
    public ResponseEntity<ActiveShift> startShift(
            Authentication authentication,
            @RequestParam String zoneId,
            @RequestParam Double lat,
            @RequestParam Double lng
    ) {
        return userRepository.findByPhoneNumber(authentication.getName())
                .map(user -> {
                    Zone zone = zoneRepository.findById(zoneId)
                            .orElseThrow(() -> new RuntimeException("Target Zone ID " + zoneId + " not defined."));
                    
                    // Terminate any previous active shift first
                    shiftRepository.findByUserAndIsActiveTrue(user).ifPresent(s -> {
                        s.setIsActive(false);
                        shiftRepository.save(s);
                    });

                    ActiveShift shift = ActiveShift.builder()
                            .user(user)
                            .zone(zone)
                            .lat(lat)
                            .lng(lng)
                            .isActive(true)
                            .startedAt(LocalDateTime.now())
                            .build();
                    
                    return ResponseEntity.ok(shiftRepository.save(shift));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/end")
    public ResponseEntity<String> endShift(Authentication authentication) {
        userRepository.findByPhoneNumber(authentication.getName()).ifPresent(user -> {
            shiftRepository.findByUserAndIsActiveTrue(user).ifPresent(s -> {
                s.setIsActive(false);
                shiftRepository.save(s);
            });
        });
        return ResponseEntity.ok("Shift terminated.");
    }
}
