package edu.station.api;
import edu.station.application.StationFacade;
import edu.station.domain.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.*;
@RestController @RequestMapping("/api")
public class StationController {
 private final StationFacade facade;
 public StationController(StationFacade facade){this.facade=facade;}
 public record CreateSensor(@NotBlank String reference,@NotBlank String name,@NotNull SensorType type,@DecimalMin("-90") @DecimalMax("90") double latitude,@DecimalMin("-180") @DecimalMax("180") double longitude,@Min(1) int intervalSeconds,double baseline,@PositiveOrZero double amplitude){}
 @PostMapping("/sensors") @ResponseStatus(HttpStatus.CREATED) public Sensor create(@Valid @RequestBody CreateSensor c){return facade.registerSensor(c.reference(),c.name(),c.type(),c.latitude(),c.longitude(),c.intervalSeconds(),c.baseline(),c.amplitude());}
 @GetMapping("/sensors") public List<Sensor> sensors(){return facade.sensors();}
 @GetMapping("/sensors/{id}") public Sensor sensor(@PathVariable UUID id){return facade.sensor(id);}
 public record UpdateSensor(@NotBlank String name,@Min(1) int intervalSeconds,double baseline,@PositiveOrZero double amplitude){}
 @PutMapping("/sensors/{id}") public Sensor update(@PathVariable UUID id,@Valid @RequestBody UpdateSensor c){return facade.update(id,c.name(),c.intervalSeconds(),c.baseline(),c.amplitude());}
 public record ChangeStatus(@NotNull SensorStatus status){}
 @PatchMapping("/sensors/{id}/status") public Sensor status(@PathVariable UUID id,@Valid @RequestBody ChangeStatus c){return facade.status(id,c.status());}
 @GetMapping("/measurements") public List<Measurement> measurements(@RequestParam(required=false) UUID sensorId,@RequestParam(required=false) SensorType type,@RequestParam(required=false) Instant from,@RequestParam(required=false) Instant to,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="100") int size){return facade.history(sensorId,type,from,to,page,size);}
 @GetMapping("/stats") public Map<String,Long> stats(){return Map.of("measurements",facade.measurementCount(),"sensors",(long)facade.sensors().size());}
 @PostMapping("/sensors/demo") @ResponseStatus(HttpStatus.CREATED) public List<Sensor> demo(){return List.of(facade.registerSensor("DEMO-TEMP-01","Thermomètre pédagogique",SensorType.TEMPERATURE,3.848,11.502,10,25,5),facade.registerSensor("DEMO-PRES-01","Baromètre pédagogique",SensorType.PRESSURE,3.848,11.502,15,1013,12),facade.registerSensor("DEMO-HUM-01","Hygromètre pédagogique",SensorType.HUMIDITY,3.848,11.502,20,65,15));}
}

@Component
class SimulationScheduler {
 private final edu.station.application.StationService service;
 SimulationScheduler(edu.station.application.StationService service){this.service=service;}
 @Scheduled(fixedDelayString="${station.simulation.tick-ms:1000}") void simulate(){for(Sensor s:service.sensors())if(s.status()==SensorStatus.ACTIVE)try{service.generate(s);}catch(RuntimeException failure){org.slf4j.LoggerFactory.getLogger(SimulationScheduler.class).warn("Échec simulation capteur {}: {}",s.id(),failure.getMessage());}}
}


