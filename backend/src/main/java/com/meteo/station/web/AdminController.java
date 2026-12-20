package com.meteo.station.web;

import com.meteo.station.dto.DashboardDto;
import com.meteo.station.service.StationFacade;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final StationFacade facade;

    public AdminController(StationFacade facade) { this.facade = facade; }

    /** Feeds the meteorologist's console: sensor positions + health + latest values. */
    @GetMapping("/dashboard")
    public DashboardDto dashboard() { return facade.dashboard(); }
}
