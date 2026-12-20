package com.meteo.station.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.locationtech.jts.geom.Point;

import java.time.Instant;

@Entity
@Table(name = "sensor")
@Getter @Setter @NoArgsConstructor
public class Sensor {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String name;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "parameter_type_id")
    private ParameterType parameterType;
    @Column(nullable = false, columnDefinition = "geometry(Point,4326)")
    private Point location;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private SensorStatus status = SensorStatus.ACTIVE;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private SensorMode mode = SensorMode.SIMULATED;
    @Column(name = "installed_at", nullable = false)
    private Instant installedAt = Instant.now();
    @Column(name = "last_seen_at")
    private Instant lastSeenAt;

    public double getLatitude()  { return location.getY(); }
    public double getLongitude() { return location.getX(); }
}
