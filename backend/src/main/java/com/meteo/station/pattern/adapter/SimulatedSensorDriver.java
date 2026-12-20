package com.meteo.station.pattern.adapter;

import com.meteo.station.domain.ParameterType;
import com.meteo.station.domain.Sensor;
import com.meteo.station.domain.SensorMode;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

/** Adaptee for the "simulation kits": mean-reverting random walk around the parameter's nominal value. */
@Component
public class SimulatedSensorDriver implements SensorDriver {
    private final Map<Long, Double> last = new ConcurrentHashMap<>();
    private final Random random = new Random();

    @Override
    public boolean supports(SensorMode mode) { return mode == SensorMode.SIMULATED; }

    @Override
    public double read(Sensor sensor) {
        ParameterType t = sensor.getParameterType();
        double range = t.getMaxValue() - t.getMinValue();
        double current = last.getOrDefault(sensor.getId(), t.getNominalValue());
        double next = current + (t.getNominalValue() - current) * 0.05 + random.nextGaussian() * range * 0.004;
        next = Math.max(t.getMinValue(), Math.min(t.getMaxValue(), next));
        last.put(sensor.getId(), next);
        return Math.round(next * 100.0) / 100.0;
    }
}
