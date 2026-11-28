package com.example.incidentservice.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.incidentservice.entity.Incident;
import com.example.incidentservice.service.IncidentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/incidents")
public class IncidentController {

    private final IncidentService incidentService;

    public IncidentController(IncidentService incidentService) {
        this.incidentService = incidentService;
    }

    @PostMapping
    public ResponseEntity<Incident> createIncident(
            @Valid @RequestBody Incident incident) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(incidentService.createIncident(incident));
    }

    @GetMapping
    public ResponseEntity<List<Incident>> getAllIncidents() {
        return ResponseEntity.ok(incidentService.getAllIncidents());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Incident> getIncidentById(@PathVariable Long id) {
        return ResponseEntity.ok(incidentService.getIncidentById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Incident> updateIncident(
            @PathVariable Long id,
            @Valid @RequestBody Incident incident) {
        return ResponseEntity.ok(
                incidentService.updateIncident(id, incident));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteIncident(@PathVariable Long id) {
        incidentService.deleteIncident(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Incident>> getByStatus(
            @PathVariable String status) {
        return ResponseEntity.ok(
                incidentService.getIncidentsByStatus(status));
    }

    @GetMapping("/severity/{severity}")
    public ResponseEntity<List<Incident>> getBySeverity(
            @PathVariable String severity) {
        return ResponseEntity.ok(
                incidentService.getIncidentsBySeverity(severity));
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<Incident>> getByType(
            @PathVariable String type) {
        return ResponseEntity.ok(
                incidentService.getIncidentsByType(type));
    }
 // Automatically allocate a resource for an incident
    @PostMapping("/{id}/auto-response")
    public ResponseEntity<Map<String, Object>> autoResponse(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                incidentService.allocateResourceAutomatically(id));
    }
}