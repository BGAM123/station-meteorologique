package com.meteo.station.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/** A client device / third-party app registered to be notified of new data. */
@Entity
@Table(name = "terminal")
@Getter @Setter @NoArgsConstructor
public class Terminal {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String name;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private TerminalType type;
    @Column(name = "callback_url")
    private String callbackUrl;      // WEBHOOK only
    @Column(name = "parameter_code")
    private String parameterCode;    // optional filter, null = every parameter
    @Column(nullable = false)
    private boolean active = true;
    @Column(name = "registered_at", nullable = false)
    private Instant registeredAt = Instant.now();
}
