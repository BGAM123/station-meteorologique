package com.meteo.station.dto;

import jakarta.validation.constraints.NotBlank;

public record ParameterTypeRequest(@NotBlank String code, @NotBlank String label, @NotBlank String unit,
                                   double minValue, double maxValue, double nominalValue) {}
