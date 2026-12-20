package com.meteo.station.config;

import com.meteo.station.domain.Geo;
import com.meteo.station.domain.ParameterType;
import com.meteo.station.domain.Sensor;
import com.meteo.station.repo.ParameterTypeRepository;
import com.meteo.station.repo.SensorRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Seeds the three required parameters and a few demo sensors around Yaoundé (only when the DB is empty). */
@Configuration
public class DataInitializer {

    @Bean
    ApplicationRunner seed(ParameterTypeRepository types, SensorRepository sensors) {
        return args -> {
            if (types.count() > 0) return;
            ParameterType temp = type("TEMPERATURE", "Température", "°C", -90, 60, 25);
            ParameterType press = type("PRESSURE", "Pression atmosphérique", "hPa", 870, 1085, 1013);
            ParameterType hum = type("HUMIDITY", "Humidité relative", "%", 0, 100, 65);
            types.save(temp); types.save(press); types.save(hum);

            sensors.save(sensor("Thermomètre Campus", temp, 3.8667, 11.5167));
            sensors.save(sensor("Baromètre Campus", press, 3.8667, 11.5167));
            sensors.save(sensor("Hygromètre Campus", hum, 3.8667, 11.5167));
            sensors.save(sensor("Thermomètre Mvan", temp, 3.8230, 11.5150));
            sensors.save(sensor("Hygromètre Bastos", hum, 3.8890, 11.5160));
        };
    }

    private static ParameterType type(String code, String label, String unit, double min, double max, double nominal) {
        ParameterType t = new ParameterType();
        t.setCode(code); t.setLabel(label); t.setUnit(unit);
        t.setMinValue(min); t.setMaxValue(max); t.setNominalValue(nominal);
        return t;
    }

    private static Sensor sensor(String name, ParameterType t, double lat, double lon) {
        Sensor s = new Sensor();
        s.setName(name); s.setParameterType(t); s.setLocation(Geo.point(lat, lon));
        return s;
    }
}
