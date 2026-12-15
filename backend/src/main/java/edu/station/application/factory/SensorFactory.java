package edu.station.application.factory;
import edu.station.domain.*;
import org.springframework.stereotype.Component;
import java.util.List;
@Component
public class SensorFactory {
 private final List<SensorCreator> creators;
 public SensorFactory(List<SensorCreator> creators){this.creators=creators;}
 public Sensor create(SensorConfig c){List<SensorCreator> matches=creators.stream().filter(x->x.supports(c.type())).toList();if(matches.size()!=1)throw new IllegalArgumentException("Nombre de fabriques incompatible avec le type "+c.type());return matches.get(0).create(c);}
}
