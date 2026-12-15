package edu.station.domain;
import java.util.*;
public final class SensorStates {
 private static final Map<SensorStatus,SensorState> STATES=new EnumMap<>(SensorStatus.class);
 static { STATES.put(SensorStatus.REGISTERED,state(SensorStatus.REGISTERED,SensorStatus.ACTIVE,SensorStatus.INACTIVE));STATES.put(SensorStatus.ACTIVE,state(SensorStatus.ACTIVE,SensorStatus.INACTIVE,SensorStatus.FAILED,SensorStatus.MAINTENANCE));STATES.put(SensorStatus.INACTIVE,state(SensorStatus.INACTIVE,SensorStatus.ACTIVE,SensorStatus.MAINTENANCE));STATES.put(SensorStatus.FAILED,state(SensorStatus.FAILED,SensorStatus.MAINTENANCE,SensorStatus.INACTIVE));STATES.put(SensorStatus.MAINTENANCE,state(SensorStatus.MAINTENANCE,SensorStatus.ACTIVE,SensorStatus.INACTIVE)); }
 private SensorStates(){}
 private static SensorState state(SensorStatus current,SensorStatus... targets){Set<SensorStatus> allowed=Set.of(targets);return new SensorState(){public SensorStatus status(){return current;}public boolean allows(SensorStatus target){return allowed.contains(target);}};}
 public static SensorState of(SensorStatus status){return STATES.get(status);}
}
