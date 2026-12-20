package com.meteo.station.dto;

import com.meteo.station.domain.Measurement;

import java.time.Instant;

/** Also the payload pushed to observers (webhook body / SSE data). */
public record MeasurementDto(Long id, Long sensorId, String sensorName, String parameter, String unit,
                             double value, Instant measuredAt, double latitude, double longitude) {
    public static MeasurementDto from(Measurement m) {
        var s = m.getSensor();
        var t = s.getParameterType();
        return new MeasurementDto(m.getId(), s.getId(), s.getName(), t.getCode(), t.getUnit(),
                m.getValue(), m.getMeasuredAt(), s.getLatitude(), s.getLongitude());
    }
}
