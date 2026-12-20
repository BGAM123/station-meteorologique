package com.meteo.station.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** A measurable parameter. Stored in DB so new parameters can be added without code changes (Open/Closed). */
@Entity
@Table(name = "parameter_type")
@Getter @Setter @NoArgsConstructor
public class ParameterType {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 40)
    private String code;          // TEMPERATURE, PRESSURE, HUMIDITY, WIND_SPEED...
    @Column(nullable = false)
    private String label;
    @Column(nullable = false, length = 20)
    private String unit;          // °C, hPa, %
    @Column(name = "min_value", nullable = false)
    private double minValue;      // physical plausibility range
    @Column(name = "max_value", nullable = false)
    private double maxValue;
    @Column(name = "nominal_value", nullable = false)
    private double nominalValue;  // used by the simulator
}
