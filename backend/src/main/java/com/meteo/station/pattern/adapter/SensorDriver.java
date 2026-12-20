package com.meteo.station.pattern.adapter;

import com.meteo.station.domain.Sensor;
import com.meteo.station.domain.SensorMode;

/**
 * ADAPTER (target interface) - hides how a value is physically obtained.
 * Real hardware (serial/MQTT/I2C via a C/C++ bridge) = one more implementation, zero change in the core.
 */
public interface SensorDriver {
    boolean supports(SensorMode mode);
    double read(Sensor sensor);
}
