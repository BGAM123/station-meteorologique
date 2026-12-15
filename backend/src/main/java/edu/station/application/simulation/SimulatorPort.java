package edu.station.application.simulation;
import edu.station.domain.Sensor;
public interface SimulatorPort { RawReading read(Sensor sensor); }
