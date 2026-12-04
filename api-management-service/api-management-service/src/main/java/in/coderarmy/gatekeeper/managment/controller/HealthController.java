package in.coderarmy.gatekeeper.managment.controller;
import in.coderarmy.gatekeeper.managment.dto.responseDto.HealthResponse;
import in.coderarmy.gatekeeper.managment.service.HealthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/health")
public class HealthController {

    public final HealthService healthService;

    public HealthController(HealthService healthService) {
        this.healthService = healthService;
    }

    @GetMapping
    public ResponseEntity<HealthResponse> health() {
        String dbStatus = healthService.getHealth();

        return ResponseEntity.ok(new HealthResponse("UP",dbStatus, LocalDateTime.now()));
    }

}





/*
    1. What is Classpath?
    Classpath is the location or collection of locations where JVM and Java tools look for compiled Java classes and resources required by an application.
 */



