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
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
@RestController @RequestMapping("/api")
public class StationController {
 private final StationFacade facade;
 public StationController(StationFacade facade){this.facade=facade;}
 public record CreateSensor(@NotBlank String reference,@NotBlank String name,@NotNull SensorType type,@DecimalMin("-90") @DecimalMax("90") double latitude,@DecimalMin("-180") @DecimalMax("180") double longitude,@Min(1) int intervalSeconds,double baseline,@PositiveOrZero double amplitude){}
 @PostMapping("/sensors") @ResponseStatus(HttpStatus.CREATED) public Sensor create(@Valid @RequestBody CreateSensor c){return facade.registerSensor(c.reference(),c.name(),c.type(),c.latitude(),c.longitude(),c.intervalSeconds(),c.baseline(),c.amplitude());}
 @GetMapping("/sensors") public List<Sensor> sensors(){return facade.sensors();}
 @GetMapping("/sensors/{id}") public Sensor sensor(@PathVariable UUID id){return facade.sensor(id);}
 @DeleteMapping("/sensors/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable UUID id){facade.delete(id);}
 public record UpdateSensor(@NotBlank String name,@Min(1) int intervalSeconds,double baseline,@PositiveOrZero double amplitude){}
 @PutMapping("/sensors/{id}") public Sensor update(@PathVariable UUID id,@Valid @RequestBody UpdateSensor c){return facade.update(id,c.name(),c.intervalSeconds(),c.baseline(),c.amplitude());}
 public record ChangeStatus(@NotNull SensorStatus status){}
 @PatchMapping("/sensors/{id}/status") public Sensor status(@PathVariable UUID id,@Valid @RequestBody ChangeStatus c){return facade.status(id,c.status());}
 @GetMapping("/measurements") public List<Measurement> measurements(@RequestParam(required=false) UUID sensorId,@RequestParam(required=false) SensorType type,@RequestParam(required=false) Instant from,@RequestParam(required=false) Instant to,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="100") int size){return facade.history(sensorId,type,from,to,page,size);}
 @GetMapping("/sensors/{id}/measurements/latest") public List<Measurement> latest(@PathVariable UUID id){return facade.latest(id);}
 @GetMapping(value="/exports/measurements.csv", produces="text/csv") public ResponseEntity<byte[]> exportMeasurements(@RequestParam(required=false) UUID sensorId,@RequestParam(required=false) SensorType type,@RequestParam(required=false) Instant from,@RequestParam(required=false) Instant to) {
  List<Measurement> rows=facade.history(sensorId,type,from,to,0,500);
  StringBuilder csv=new StringBuilder("id,sensorId,type,value,unit,measuredAt,receivedAt\r\n");
  for(Measurement m:rows) csv.append(m.id()).append(',').append(m.sensorId()).append(',').append(m.type()).append(',').append(m.value()).append(',').append(m.unit()).append(',').append(m.measuredAt()).append(',').append(m.receivedAt()).append("\r\n");
  return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=mesures-station.csv").contentType(new MediaType("text","csv",java.nio.charset.StandardCharsets.UTF_8)).body(csv.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
 }
 @GetMapping(value="/exports/measurements.xlsx", produces="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet") public ResponseEntity<byte[]> exportMeasurementsXlsx(@RequestParam(required=false) UUID sensorId,@RequestParam(required=false) SensorType type,@RequestParam(required=false) Instant from,@RequestParam(required=false) Instant to) throws java.io.IOException {
  List<Measurement> rows=facade.history(sensorId,type,from,to,0,500);
  try(org.apache.poi.xssf.usermodel.XSSFWorkbook workbook=new org.apache.poi.xssf.usermodel.XSSFWorkbook();java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream()) {
   var sheet=workbook.createSheet("Mesures");var header=sheet.createRow(0);String[] columns={"Identifiant","Capteur","Type","Valeur","Unité","Mesurée le","Reçue le"};for(int i=0;i<columns.length;i++)header.createCell(i).setCellValue(columns[i]);
   int row=1;for(Measurement m:rows){var cells=sheet.createRow(row++);cells.createCell(0).setCellValue(m.id().toString());cells.createCell(1).setCellValue(m.sensorId().toString());cells.createCell(2).setCellValue(m.type().name());cells.createCell(3).setCellValue(m.value());cells.createCell(4).setCellValue(m.unit());cells.createCell(5).setCellValue(m.measuredAt().toString());cells.createCell(6).setCellValue(m.receivedAt().toString());}
   for(int i=0;i<columns.length;i++)sheet.autoSizeColumn(i);workbook.write(out);
   return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=mesures-station.xlsx").contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")).body(out.toByteArray());
  }
 }
 @GetMapping("/stats") public Map<String,Long> stats(){return Map.of("measurements",facade.measurementCount(),"sensors",(long)facade.sensors().size());}
 @PostMapping("/sensors/demo") @ResponseStatus(HttpStatus.CREATED) public List<Sensor> demo(){return List.of(facade.registerSensor("DEMO-TEMP-01","Thermomètre pédagogique",SensorType.TEMPERATURE,3.848,11.502,10,25,5),facade.registerSensor("DEMO-PRES-01","Baromètre pédagogique",SensorType.PRESSURE,3.848,11.502,15,1013,12),facade.registerSensor("DEMO-HUM-01","Hygromètre pédagogique",SensorType.HUMIDITY,3.848,11.502,20,65,15));}
}

@Component
class SimulationScheduler {
 private final edu.station.application.StationService service;
 SimulationScheduler(edu.station.application.StationService service){this.service=service;}
 @Scheduled(fixedDelayString="${station.simulation.tick-ms:1000}") void simulate(){for(Sensor s:service.sensors())if(s.status()==SensorStatus.ACTIVE)try{service.generate(s);}catch(RuntimeException failure){org.slf4j.LoggerFactory.getLogger(SimulationScheduler.class).warn("Échec simulation capteur {}: {}",s.id(),failure.getMessage());}}
}


