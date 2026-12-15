package edu.station.application.factory;
import edu.station.domain.*;
public interface SensorCreator { boolean supports(SensorType type); Sensor create(SensorConfig config); }
