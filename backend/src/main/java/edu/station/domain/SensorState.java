package edu.station.domain;
public interface SensorState { SensorStatus status(); boolean allows(SensorStatus target); }
