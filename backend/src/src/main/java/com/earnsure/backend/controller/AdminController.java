package com.earnsure.backend.controller;

import com.earnsure.backend.model.EnvironmentalLog;
import com.earnsure.backend.model.Zone;
import com.earnsure.backend.repository.EnvironmentalLogRepository;
import com.earnsure.backend.repository.ZoneRepository;
import com.earnsure.backend.service.WeatherPollingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final ZoneRepository zoneRepository;
    private final EnvironmentalLogRepository logRepository;
    private final WeatherPollingService weatherService;

    @GetMapping("/zones")
    public ResponseEntity<List<Zone>> getAllZones() {
        return ResponseEntity.ok(zoneRepository.findAll());
    }

    @PostMapping("/zones")
    public ResponseEntity<Zone> createZone(@RequestBody Zone zone) {
        return ResponseEntity.ok(zoneRepository.save(zone));
    }

    @GetMapping("/oracle-logs")
    public ResponseEntity<List<EnvironmentalLog>> getOracleLogs(@RequestParam(required = false) String zoneId) {
        if (zoneId != null) {
            return zoneRepository.findById(zoneId)
                    .map(z -> ResponseEntity.ok(logRepository.findByZoneAndIsTriggerEventTrueOrderByRecordedAtDesc(z)))
                    .orElse(ResponseEntity.notFound().build());
        }
        return ResponseEntity.ok(logRepository.findAll());
    }

    @PostMapping("/trigger-weather-poll")
    public ResponseEntity<String> manualWeatherPoll() {
        weatherService.pollOracleWeather();
        return ResponseEntity.ok("Manual Oracle weather polling initiated.");
    }
}
