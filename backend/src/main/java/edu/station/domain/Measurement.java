package edu.station.domain;
import java.time.Instant;
import java.util.UUID;
public record Measurement(UUID id, UUID sensorId, SensorType type, double value, String unit, Instant measuredAt, Instant receivedAt) {
 public Measurement { if(id==null||sensorId==null||type==null||unit==null||measuredAt==null||receivedAt==null||!Double.isFinite(value)||!unit.equals(type.unit)) throw new IllegalArgumentException("Structure de mesure invalide"); }
 public static Builder builder(){return new Builder();}
 public static class Builder {
  private UUID sensorId; private SensorType type; private Double value; private String unit; private Instant measuredAt,receivedAt;
  public Builder sensorId(UUID v){sensorId=v;return this;} public Builder type(SensorType v){type=v;return this;} public Builder value(double v){value=v;return this;} public Builder unit(String v){unit=v;return this;} public Builder measuredAt(Instant v){measuredAt=v;return this;} public Builder receivedAt(Instant v){receivedAt=v;return this;}
  public Measurement build(){if(sensorId==null||type==null||value==null||unit==null||measuredAt==null||receivedAt==null)throw new IllegalStateException("Champs de mesure manquants");return new Measurement(UUID.randomUUID(),sensorId,type,value,unit,measuredAt,receivedAt);}
 }
 public static Measurement of(Sensor s,double value){Instant now=Instant.now();return builder().sensorId(s.id()).type(s.type()).value(value).unit(s.type().unit).measuredAt(now).receivedAt(now).build();}
}
