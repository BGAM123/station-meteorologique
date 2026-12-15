package edu.station.infrastructure;
import edu.station.domain.*;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="measurements")
class MeasurementEntity {
 @Id UUID id; @Column(name="sensor_id",nullable=false) UUID sensorId; @Enumerated(EnumType.STRING) @Column(nullable=false) SensorType type;
 @Column(nullable=false) double value; @Column(nullable=false) String unit; @Column(name="measured_at",nullable=false) Instant measuredAt; @Column(name="received_at",nullable=false) Instant receivedAt;
 protected MeasurementEntity(){}
 MeasurementEntity(Measurement m){id=m.id();sensorId=m.sensorId();type=m.type();value=m.value();unit=m.unit();measuredAt=m.measuredAt();receivedAt=m.receivedAt();}
}
