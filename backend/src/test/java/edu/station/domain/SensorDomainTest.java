package edu.station.domain;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class SensorDomainTest {
 @Test void activeCanFailButRegisteredCannotFail(){Sensor s=Sensor.create("A","Capteur",SensorType.TEMPERATURE,0,0,10,20,2);assertEquals(SensorStatus.FAILED,s.transition(SensorStatus.FAILED).status());Sensor registered=new Sensor(s.id(),s.reference(),s.name(),s.type(),s.latitude(),s.longitude(),SensorStatus.REGISTERED,s.intervalSeconds(),s.baseline(),s.amplitude(),s.createdAt());assertThrows(IllegalStateException.class,()->registered.transition(SensorStatus.FAILED));}
 @Test void measurementBuilderRequiresEveryField(){assertThrows(IllegalStateException.class,()->Measurement.builder().build());}
 @Test void measurementRejectsWrongUnit(){Sensor s=Sensor.create("B","Capteur",SensorType.HUMIDITY,0,0,10,50,5);assertThrows(IllegalArgumentException.class,()->Measurement.builder().sensorId(s.id()).type(s.type()).value(50).unit("°C").measuredAt(java.time.Instant.now()).receivedAt(java.time.Instant.now()).build());}
}
