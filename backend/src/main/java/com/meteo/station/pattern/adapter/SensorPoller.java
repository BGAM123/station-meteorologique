package com.meteo.station.pattern.adapter;

import com.meteo.station.domain.Sensor;
import com.meteo.station.domain.SensorMode;
import com.meteo.station.domain.SensorStatus;
import com.meteo.station.dto.MeasurementRequest;
import com.meteo.station.repo.SensorRepository;
import com.meteo.station.service.MeasurementService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/** Periodically acquires a value from every active SIMULATED sensor through its driver. */
@Component
@ConditionalOnProperty(name = "station.simulation.enabled", havingValue = "true", matchIfMissing = true)
public class SensorPoller {
    private static final Logger log = LoggerFactory.getLogger(SensorPoller.class);

    private final SensorRepository sensors;
    private final List<SensorDriver> drivers;
    private final MeasurementService measurements;

    public SensorPoller(SensorRepository sensors, List<SensorDriver> drivers, MeasurementService measurements) {
        this.sensors = sensors;
        this.drivers = drivers;
        this.measurements = measurements;
    }

    @Scheduled(fixedDelayString = "${station.simulation.interval-ms:5000}")
    public void poll() {
        for (Sensor s : sensors.findByStatusAndMode(SensorStatus.ACTIVE, SensorMode.SIMULATED)) {
            try {
                SensorDriver driver = drivers.stream().filter(d -> d.supports(s.getMode())).findFirst()
                        .orElseThrow(() -> new IllegalStateException("No driver for mode " + s.getMode()));
                measurements.record(new MeasurementRequest(s.getId(), driver.read(s), null));
            } catch (Exception e) {
                log.warn("Acquisition failed for sensor {}: {}", s.getId(), e.getMessage());
            }
        }
    }
}
