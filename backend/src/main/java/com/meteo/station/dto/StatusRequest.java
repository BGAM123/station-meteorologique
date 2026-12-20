package com.meteo.station.dto;

import com.meteo.station.domain.SensorStatus;
import jakarta.validation.constraints.NotNull;

public record StatusRequest(@NotNull SensorStatus status) {}
