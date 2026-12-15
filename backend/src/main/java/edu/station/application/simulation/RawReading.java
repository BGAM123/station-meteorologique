package edu.station.application.simulation;
import java.time.Instant;
public record RawReading(double value,String unit,Instant measuredAt) {}
