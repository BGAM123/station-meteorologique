package edu.station.application.port;
import edu.station.domain.*;
import java.time.Instant;
import java.util.UUID;
public record MeasurementCriteria(UUID sensorId,SensorType type,Instant from,Instant to,int page,int size) {
 public MeasurementCriteria { if(page<0||size<1||size>500||(from!=null&&to!=null&&from.isAfter(to)))throw new IllegalArgumentException("Filtres de recherche invalides"); }
}
