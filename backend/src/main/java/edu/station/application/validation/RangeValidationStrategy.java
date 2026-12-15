package edu.station.application.validation;
import edu.station.domain.*;
import org.springframework.stereotype.Component;
@Component
public class RangeValidationStrategy implements MeasurementValidationStrategy {
 public boolean supports(SensorType type){return true;}
 public void validate(Measurement m){if(m.value()<m.type().min||m.value()>m.type().max)throw new IllegalArgumentException("Valeur hors plage pour "+m.type());}
}
