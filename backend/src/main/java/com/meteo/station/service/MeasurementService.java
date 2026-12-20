package com.meteo.station.service;

import com.meteo.station.domain.Measurement;
import com.meteo.station.domain.ParameterType;
import com.meteo.station.domain.Sensor;
import com.meteo.station.domain.SensorStatus;
import com.meteo.station.dto.MeasurementDto;
import com.meteo.station.dto.MeasurementRequest;
import com.meteo.station.pattern.observer.MeasurementSubject;
import com.meteo.station.repo.MeasurementRepository;
import com.meteo.station.repo.SensorRepository;
import com.meteo.station.web.ApiException;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class MeasurementService {
    private final MeasurementRepository measurements;
    private final SensorRepository sensors;
    private final MeasurementSubject subject;

    public MeasurementService(MeasurementRepository measurements, SensorRepository sensors, MeasurementSubject subject) {
        this.measurements = measurements;
        this.sensors = sensors;
        this.subject = subject;
    }

    /** Ingestion: validate -> store (history) -> notify observers once the transaction is committed. */
    @Transactional
    public MeasurementDto record(MeasurementRequest r) {
        Sensor sensor = sensors.findById(r.sensorId()).orElseThrow(() -> ApiException.notFound("Sensor " + r.sensorId()));
        if (sensor.getStatus() != SensorStatus.ACTIVE) {
            throw ApiException.conflict("Sensor " + sensor.getId() + " is " + sensor.getStatus());
        }
        ParameterType t = sensor.getParameterType();
        if (r.value() < t.getMinValue() || r.value() > t.getMaxValue()) {
            throw ApiException.badRequest("Value %s outside physical range [%s, %s] %s for %s"
                    .formatted(r.value(), t.getMinValue(), t.getMaxValue(), t.getUnit(), t.getCode()));
        }
        Instant now = Instant.now();
        Measurement m = new Measurement();
        m.setSensor(sensor);
        m.setValue(r.value());
        m.setMeasuredAt(r.measuredAt() != null ? r.measuredAt() : now);
        m.setReceivedAt(now);
        measurements.save(m);
        sensor.setLastSeenAt(now);

        MeasurementDto dto = MeasurementDto.from(m);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCommit() { subject.notifyObservers(dto); }
        });
        return dto;
    }

    @Transactional(readOnly = true)
    public List<MeasurementDto> history(Long sensorId, String parameterCode, Instant from, Instant to, int limit) {
        Instant end = to != null ? to : Instant.now();
        Instant start = from != null ? from : end.minus(Duration.ofHours(24));
        int size = Math.max(1, Math.min(limit, 50_000));

        Specification<Measurement> spec = (root, q, cb) -> {
            List<Predicate> p = new ArrayList<>();
            if (sensorId != null) p.add(cb.equal(root.get("sensor").get("id"), sensorId));
            if (parameterCode != null && !parameterCode.isBlank()) {
                p.add(cb.equal(root.get("sensor").get("parameterType").get("code"), parameterCode.trim().toUpperCase()));
            }
            p.add(cb.between(root.get("measuredAt"), start, end));
            return cb.and(p.toArray(new Predicate[0]));
        };
        return measurements.findAll(spec, PageRequest.of(0, size, Sort.by(Sort.Direction.DESC, "measuredAt")))
                .getContent().stream().map(MeasurementDto::from).toList();
    }

    @Transactional(readOnly = true)
    public List<MeasurementDto> latestPerSensor() {
        return measurements.findLatestPerSensor().stream().map(MeasurementDto::from).toList();
    }
}
