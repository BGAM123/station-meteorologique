package com.meteo.station.pattern.observer;

import com.meteo.station.dto.MeasurementDto;

/** OBSERVER (GoF) - a terminal interested in new measurements. */
public interface MeasurementObserver {
    boolean accepts(MeasurementDto measurement);
    void update(MeasurementDto measurement) throws Exception;
    void close();
}
