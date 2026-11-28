package com.example.incidentservice.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.example.incidentservice.client.ResourceClient;
import com.example.incidentservice.client.ResponseClient;
import com.example.incidentservice.entity.Incident;
import com.example.incidentservice.repository.IncidentRepository;

@Service
public class IncidentService {

    private final IncidentRepository incidentRepository;
    private final ResourceClient resourceClient;
    private final ResponseClient responseClient;

    public IncidentService(
            IncidentRepository incidentRepository,
            ResourceClient resourceClient,
            ResponseClient responseClient) {
        this.incidentRepository = incidentRepository;
        this.resourceClient = resourceClient;
        this.responseClient = responseClient;
    }

    public Incident createIncident(Incident incident) {
        incident.setId(null);
        incident.setStatus("REPORTED");
        return incidentRepository.save(incident);
    }

    public List<Incident> getAllIncidents() {
        return incidentRepository.findAll();
    }

    public Incident getIncidentById(Long id) {
        return incidentRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Incident not found with ID: " + id));
    }

    public Incident updateIncident(Long id, Incident updatedIncident) {
        Incident existing = getIncidentById(id);
        existing.setDescription(updatedIncident.getDescription());
        existing.setLocation(updatedIncident.getLocation());
        existing.setSeverity(updatedIncident.getSeverity());
        existing.setType(updatedIncident.getType());
        return incidentRepository.save(existing);
    }

    public void deleteIncident(Long id) {
        Incident incident = getIncidentById(id);
        incidentRepository.delete(incident);
    }

    public List<Incident> getIncidentsByStatus(String status) {
        return incidentRepository.findByStatus(status);
    }

    public List<Incident> getIncidentsBySeverity(String severity) {
        return incidentRepository.findBySeverity(severity);
    }

    public List<Incident> getIncidentsByType(String type) {
        return incidentRepository.findByType(type);
    }

    public Map<String, Object> allocateResourceAutomatically(Long id) {

        Incident incident = getIncidentById(id);

        List<Map<String, Object>> existingResponses =
                responseClient.getResponsesByIncident(id);

        if (!existingResponses.isEmpty()) {
            return existingResponses.get(0);
        }

        String requiredType;

        switch (incident.getType().toLowerCase()) {
            case "fire":
                requiredType = "FIRE_TRUCK";
                break;
            case "medical":
            case "accident":
                requiredType = "AMBULANCE";
                break;
            case "rescue":
                requiredType = "RESCUE_TEAM";
                break;
            default:
                throw new RuntimeException(
                        "No resource category configured for incident type: "
                        + incident.getType());
        }

        List<Map<String,Object>> resources =
                resourceClient.getAvailableResourcesByType(requiredType);

        Map<String,Object> selectedResource = resources.stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException(
                        "No available resource found for: " + requiredType));

        Long resourceId = Long.valueOf(
                selectedResource.get("id").toString());

        Map<String, Object> assignedResource =
                resourceClient.assignResource(resourceId);

        Map<String, Object> response = Map.of(
                "incidentId", id,
                "resourceId", resourceId,
                "responseType", requiredType,
                "assignedTeam", String.valueOf(
                        assignedResource.get("name")),
                "status", "ASSIGNED"
        );

        Map<String, Object> savedResponse =
                responseClient.createResponse(response);

        incident.setStatus("IN_PROGRESS");
        incidentRepository.save(incident);

        return savedResponse;
    }
}