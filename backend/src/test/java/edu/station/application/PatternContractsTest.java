package edu.station.application;
import edu.station.application.factory.*;
import edu.station.application.port.*;
import edu.station.application.simulation.*;
import edu.station.application.validation.*;
import edu.station.domain.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class PatternContractsTest {
 @Test void factorySelectsMatchingCreator(){SensorFactory f=new SensorFactory(java.util.List.of(new DefaultSensorCreator()));Sensor s=f.create(new SensorConfig("X","test",SensorType.PRESSURE,0,0,5,1000,10));assertEquals(SensorType.PRESSURE,s.type());}
 @Test void adapterMapsRawReadingAndValidationRejectsOutOfRange(){Sensor s=Sensor.create("X","test",SensorType.HUMIDITY,0,0,5,50,5);var raw=new RawReading(150,"%",java.time.Instant.now());Measurement m=new CanonicalMeasurementAdapter().adapt(s,raw);assertThrows(IllegalArgumentException.class,()->new RangeValidationStrategy().validate(m));}
 @Test void criteriaRejectsReversedPeriod(){assertThrows(IllegalArgumentException.class,()->new MeasurementCriteria(null,null,java.time.Instant.parse("2026-02-01T00:00:00Z"),java.time.Instant.parse("2026-01-01T00:00:00Z"),0,20));}
}
