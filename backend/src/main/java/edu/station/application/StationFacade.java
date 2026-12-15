package edu.station.application;
import edu.station.application.port.MeasurementCriteria;
import edu.station.domain.*;
import org.springframework.stereotype.Component;
import java.time.Instant;
import java.util.*;
@Component
public class StationFacade {
 private final StationService station; private final MeasurementQueryUseCase queries;
 public StationFacade(StationService station,MeasurementQueryUseCase queries){this.station=station;this.queries=queries;}
 public Sensor registerSensor(String ref,String name,SensorType type,double lat,double lon,int interval,double base,double amplitude){return station.create(ref,name,type,lat,lon,interval,base,amplitude);}
 public List<Sensor> sensors(){return station.sensors();}
 public List<Measurement> history(UUID sensorId,SensorType type,Instant from,Instant to,int page,int size){return queries.search(new MeasurementCriteria(sensorId,type,from,to,page,size));}
 public long measurementCount(){return queries.count();}
}
