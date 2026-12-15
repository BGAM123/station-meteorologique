package edu.station.domain;
public record SensorConfig(String reference,String name,SensorType type,double latitude,double longitude,int intervalSeconds,double baseline,double amplitude) {}
