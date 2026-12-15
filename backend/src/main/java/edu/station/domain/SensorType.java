package edu.station.domain;
public enum SensorType {
 TEMPERATURE("°C", -50, 60), PRESSURE("hPa", 800, 1100), HUMIDITY("%", 0, 100);
 public final String unit; public final double min,max;
 SensorType(String unit,double min,double max){this.unit=unit;this.min=min;this.max=max;}
}
