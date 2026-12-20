package com.meteo.station.dto;

import com.meteo.station.domain.ParameterType;

public record ParameterTypeDto(Long id, String code, String label, String unit,
                               double minValue, double maxValue, double nominalValue) {
    public static ParameterTypeDto from(ParameterType t) {
        return new ParameterTypeDto(t.getId(), t.getCode(), t.getLabel(), t.getUnit(),
                t.getMinValue(), t.getMaxValue(), t.getNominalValue());
    }
}
