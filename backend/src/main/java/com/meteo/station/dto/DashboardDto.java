package com.meteo.station.dto;

import java.util.List;
import java.util.Map;

public record DashboardDto(List<SensorDto> sensors, List<MeasurementDto> latest,
                           Map<String, Long> sensorsByHealth, long activeTerminals) {}
