package com.meteo.station.pattern.factory;

import com.meteo.station.domain.Geo;
import com.meteo.station.domain.ParameterType;
import com.meteo.station.domain.Sensor;
import com.meteo.station.domain.SensorMode;
import com.meteo.station.dto.SensorRequest;
import org.springframework.stereotype.Component;

/** FACTORY METHOD - single place that knows how to build a geolocated Sensor. */
@Component
public class SensorFactory {
    public Sensor create(SensorRequest r, ParameterType type) {
        Sensor s = new Sensor();
        s.setName(r.name());
        s.setParameterType(type);
        s.setLocation(Geo.point(r.latitude(), r.longitude()));
        s.setMode(r.mode() == null ? SensorMode.SIMULATED : r.mode());
        return s;
    }
}
