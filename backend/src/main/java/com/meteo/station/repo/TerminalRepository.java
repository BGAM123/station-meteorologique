package com.meteo.station.repo;

import com.meteo.station.domain.Terminal;
import com.meteo.station.domain.TerminalType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TerminalRepository extends JpaRepository<Terminal, Long> {
    List<Terminal> findByActiveTrueAndType(TerminalType type);
    long countByActiveTrue();
}
