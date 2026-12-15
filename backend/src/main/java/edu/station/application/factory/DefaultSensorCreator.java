package edu.station.application.factory;
import edu.station.domain.*;
import org.springframework.stereotype.Component;
@Component
public class DefaultSensorCreator implements SensorCreator {
 public boolean supports(SensorType type){return type!=null;}
 public Sensor create(SensorConfig c){return Sensor.create(c.reference(),c.name(),c.type(),c.latitude(),c.longitude(),c.intervalSeconds(),c.baseline(),c.amplitude());}
}
