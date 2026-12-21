package edu.station.application;
import edu.station.application.factory.SensorFactory; import edu.station.application.port.*; import edu.station.application.simulation.*; import edu.station.application.validation.*; import edu.station.domain.*;
import org.springframework.stereotype.Service; import org.springframework.context.ApplicationEventPublisher; import org.springframework.transaction.annotation.Transactional; import java.util.*;
@Service public class StationService {
 private final SensorRepository sensors; private final MeasurementRepository measurements; private final SensorFactory factory; private final SimulatorPort simulator; private final MeasurementAdapter adapter; private final List<MeasurementValidationStrategy> validators; private final ApplicationEventPublisher events;
 public StationService(SensorRepository s,MeasurementRepository m,SensorFactory f,SimulatorPort sim,MeasurementAdapter a,List<MeasurementValidationStrategy> v,ApplicationEventPublisher e){sensors=s;measurements=m;factory=f;simulator=sim;adapter=a;validators=v;events=e;}
 public Sensor create(String ref,String name,SensorType type,double lat,double lon,int interval,double base,double amp){if(sensors.findByReference(ref).isPresent())throw new IllegalArgumentException("Référence déjà utilisée");return sensors.save(factory.create(new SensorConfig(ref,name,type,lat,lon,interval,base,amp)));}
 public List<Sensor> sensors(){return sensors.findAll();} public Sensor get(UUID id){return sensors.findById(id).orElseThrow(()->new NoSuchElementException("Capteur absent"));}
 public Sensor update(UUID id,String name,int interval,double baseline,double amplitude){Sensor old=get(id);Sensor changed=new Sensor(old.id(),old.reference(),name,old.type(),old.latitude(),old.longitude(),old.status(),interval,baseline,amplitude,old.createdAt());return sensors.save(changed);}
 public Sensor status(UUID id,SensorStatus target){return sensors.save(get(id).transition(target));}
 @Transactional public void delete(UUID id){get(id);measurements.deleteBySensorId(id);sensors.delete(id);}
 public List<Measurement> latest(UUID id){return measurements.latest(id,100);}
 @Transactional public void generate(Sensor s){Measurement m=adapter.adapt(s,simulator.read(s));if(!s.id().equals(m.sensorId())||s.type()!=m.type())throw new IllegalArgumentException("Mesure incompatible");MeasurementValidationStrategy v=validators.stream().filter(x->x.supports(m.type())).findFirst().orElseThrow();v.validate(m);measurements.save(m);events.publishEvent(m);}
 public long count(){return measurements.count();}
}
