package com.earnsure.backend.service;

import com.earnsure.backend.model.EnvironmentalLog;
import com.earnsure.backend.model.Zone;
import com.earnsure.backend.repository.EnvironmentalLogRepository;
import com.earnsure.backend.repository.ZoneRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Slf4j
public class WeatherPollingService {

    private final ZoneRepository zoneRepository;
    private final EnvironmentalLogRepository logRepository;
    private final PayoutEngine payoutEngine;

    private final Random random = new Random();

    // Runs every 30 minutes for each active zone
    @Scheduled(fixedRate = 1800000) 
    @Transactional
    public void pollOracleWeather() {
        log.info("ORACLE STATUS: Polling OpenWeatherMap for active platform zones.");
        List<Zone> zones = zoneRepository.findAll();
        
        for (Zone zone : zones) {
            // SIMULATED WEATHER API CALL: Rain > 5mm or Temp > 45C triggers event
            double rainMmPerHour = random.nextDouble() * 10.0;
            double temperatureC = 30 + (random.nextDouble() * 20);
            
            boolean isTrigger = (rainMmPerHour > 5.0) || (temperatureC > 45.0);
            
            EnvironmentalLog environmentalLog = EnvironmentalLog.builder()
                    .zone(zone)
                    .weatherCondition(rainMmPerHour > 5.0 ? "HEAVY_RAIN" : (temperatureC > 45.0 ? "EXTREME_HEAT" : "NORMAL"))
                    .intensity(rainMmPerHour > 5.0 ? rainMmPerHour : (temperatureC > 45.0 ? temperatureC : 0.0))
                    .isTriggerEvent(isTrigger)
                    .build();
            
            logRepository.save(environmentalLog);
            
            if (isTrigger) {
                log.info("TRIGGER EVENT IN ZONE {}: Rain: {}mm/hr, Temp: {}C. Activating parametric contracts.", 
                    zone.getName(), rainMmPerHour, temperatureC);
                payoutEngine.initiateSmartContracts(zone.getId(), environmentalLog.getId());
            }
        }
    }
}
