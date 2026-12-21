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
 public Sensor sensor(UUID id){return station.get(id);}
 public Sensor status(UUID id,SensorStatus status){return station.status(id,status);}
 public Sensor update(UUID id,String name,int interval,double baseline,double amplitude){return station.update(id,name,interval,baseline,amplitude);}
 public void delete(UUID id){station.delete(id);}
 public List<Measurement> latest(UUID id){station.get(id);return queries.latest(id);}
 public List<Measurement> history(UUID sensorId,SensorType type,Instant from,Instant to,int page,int size){return queries.search(new MeasurementCriteria(sensorId,type,from,to,page,size));}
 public long measurementCount(){return queries.count();}
}
