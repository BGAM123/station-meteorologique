package edu.station.domain;
import java.time.Instant;
import java.util.UUID;
public record Sensor(UUID id, String reference, String name, SensorType type, double latitude, double longitude,
                     SensorStatus status, int intervalSeconds, double baseline, double amplitude, Instant createdAt) {
 public Sensor { if(id==null||reference==null||reference.isBlank()||name==null||name.isBlank()||type==null||status==null||createdAt==null)throw new IllegalArgumentException("Champs obligatoires manquants");if(latitude < -90||latitude>90||longitude < -180||longitude>180)throw new IllegalArgumentException("Coordonnées hors limites");if(intervalSeconds<1||!Double.isFinite(baseline)||!Double.isFinite(amplitude)||amplitude<0)throw new IllegalArgumentException("Configuration invalide"); }
 public static Sensor create(String ref,String name,SensorType type,double lat,double lon,int interval,double base,double amp){return new Sensor(UUID.randomUUID(),ref,name,type,lat,lon,SensorStatus.ACTIVE,interval,base,amp,Instant.now());}
 public Sensor transition(SensorStatus target){if(!SensorStates.of(status).allows(target))throw new IllegalStateException("Transition interdite: "+status+" -> "+target);return new Sensor(id,reference,name,type,latitude,longitude,target,intervalSeconds,baseline,amplitude,createdAt);}
}
