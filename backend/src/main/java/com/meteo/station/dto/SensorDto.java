package com.meteo.station.dto;

import com.meteo.station.domain.Sensor;
import com.meteo.station.domain.SensorMode;
import com.meteo.station.domain.SensorStatus;

import java.time.Instant;

public record SensorDto(Long id, String name, String parameter, String unit, double latitude, double longitude,
                        SensorStatus status, SensorMode mode, Instant lastSeenAt, String health) {

    private static final long OFFLINE_AFTER_SECONDS = 120;

    public static SensorDto from(Sensor s) {
        String health;
        if (s.getStatus() != SensorStatus.ACTIVE) {
            health = s.getStatus().name();
        } else {
            boolean fresh = s.getLastSeenAt() != null
                    && s.getLastSeenAt().isAfter(Instant.now().minusSeconds(OFFLINE_AFTER_SECONDS));
            health = fresh ? "ONLINE" : "OFFLINE";
        }
        return new SensorDto(s.getId(), s.getName(), s.getParameterType().getCode(), s.getParameterType().getUnit(),
                s.getLatitude(), s.getLongitude(), s.getStatus(), s.getMode(), s.getLastSeenAt(), health);
    }
}
