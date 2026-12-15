package edu.station.infrastructure;
import edu.station.domain.*;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="sensors")
public class SensorEntity {
 @Id UUID id; @Column(nullable=false,unique=true) String reference; @Column(nullable=false) String name;
 @Enumerated(EnumType.STRING) @Column(nullable=false) SensorType type;
 @Column(nullable=false) double latitude; @Column(nullable=false) double longitude;
 @Enumerated(EnumType.STRING) @Column(nullable=false) SensorStatus status;
 @Column(name="interval_seconds",nullable=false) int intervalSeconds; @Column(nullable=false) double baseline; @Column(nullable=false) double amplitude; @Column(name="created_at",nullable=false) Instant createdAt;
 protected SensorEntity(){}
 SensorEntity(Sensor s){id=s.id();reference=s.reference();name=s.name();type=s.type();latitude=s.latitude();longitude=s.longitude();status=s.status();intervalSeconds=s.intervalSeconds();baseline=s.baseline();amplitude=s.amplitude();createdAt=s.createdAt();}
 Sensor toDomain(){return new Sensor(id,reference,name,type,latitude,longitude,status,intervalSeconds,baseline,amplitude,createdAt);}
}
