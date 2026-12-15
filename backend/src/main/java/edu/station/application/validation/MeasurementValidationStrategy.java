package edu.station.application.validation;
import edu.station.domain.*;
public interface MeasurementValidationStrategy { boolean supports(SensorType type); void validate(Measurement measurement); }
