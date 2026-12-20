package com.meteo.station.dto;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record MeasurementRequest(@NotNull Long sensorId, @NotNull Double value, Instant measuredAt) {}
