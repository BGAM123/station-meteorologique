package com.meteo.station.pattern.observer;

import com.meteo.station.dto.MeasurementDto;

/** Template: optional filter on the parameter (e.g. a display that only shows TEMPERATURE). */
public abstract class FilteredObserver implements MeasurementObserver {
    private final String parameterCode;

    protected FilteredObserver(String parameterCode) {
        this.parameterCode = parameterCode;
    }

    @Override
    public boolean accepts(MeasurementDto m) {
        return parameterCode == null || parameterCode.isBlank() || parameterCode.equalsIgnoreCase(m.parameter());
    }
}
