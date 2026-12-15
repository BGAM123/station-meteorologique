package edu.station.application.simulation;
import edu.station.domain.*;
public interface MeasurementAdapter { boolean supports(SensorType type); Measurement adapt(Sensor sensor,RawReading reading); }
