package com.meteo.station.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/** Append-only: every reading is kept, which gives the required history. */
@Entity
@Table(name = "measurement",
       indexes = @Index(name = "idx_measurement_sensor_time", columnList = "sensor_id, measured_at"))
@Getter @Setter @NoArgsConstructor
public class Measurement {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sensor_id")
    private Sensor sensor;
    @Column(name = "reading_value", nullable = false)
    private double value;
    @Column(name = "measured_at", nullable = false)
    private Instant measuredAt;
    @Column(name = "received_at", nullable = false)
    private Instant receivedAt = Instant.now();
}
