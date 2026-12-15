package edu.station.application.simulation;
import edu.station.domain.*;
import org.springframework.stereotype.Component;
import java.time.Instant;
@Component
public class CanonicalMeasurementAdapter implements MeasurementAdapter {
 public boolean supports(SensorType type){return type!=null;}
 public Measurement adapt(Sensor s,RawReading r){return Measurement.builder().sensorId(s.id()).type(s.type()).value(r.value()).unit(r.unit()).measuredAt(r.measuredAt()).receivedAt(Instant.now()).build();}
}
