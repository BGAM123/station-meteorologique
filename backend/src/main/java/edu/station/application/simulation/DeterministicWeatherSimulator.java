package edu.station.application.simulation;
import edu.station.domain.*;
import org.springframework.stereotype.Component;
import java.time.Instant;
import java.util.concurrent.ThreadLocalRandom;
@Component
public class DeterministicWeatherSimulator implements SimulatorPort {
 public RawReading read(Sensor s){double phase=Instant.now().getEpochSecond()/900.0;double value=s.baseline()+Math.sin(phase)*s.amplitude()+(ThreadLocalRandom.current().nextDouble()-.5)*s.amplitude()*.15;return new RawReading(value,s.type().unit,Instant.now());}
}
