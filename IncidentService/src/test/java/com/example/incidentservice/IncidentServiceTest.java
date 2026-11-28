package com.example.incidentservice;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.example.incidentservice.client.ResourceClient;
import com.example.incidentservice.client.ResponseClient;
import com.example.incidentservice.entity.Incident;
import com.example.incidentservice.repository.IncidentRepository;
import com.example.incidentservice.service.IncidentService;

class IncidentServiceTest {

    @Mock
    private IncidentRepository incidentRepository;

    @Mock
    private ResourceClient resourceClient;

    @Mock
    private ResponseClient responseClient;

    @InjectMocks
    private IncidentService incidentService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // Test 1: Get all incidents
    @Test
    void testGetAllIncidents() {

        Incident incident = new Incident(
                "Fire accident",
                "Vijayawada",
                "HIGH",
                "REPORTED",
                "Fire"
        );

        when(incidentRepository.findAll())
                .thenReturn(List.of(incident));

        List<Incident> result =
                incidentService.getAllIncidents();

        assertEquals(1, result.size());
        assertEquals("Fire accident",
                result.get(0).getDescription());

        verify(incidentRepository).findAll();
    }

    // Test 2: Get incident by ID
    @Test
    void testGetIncidentById() {

        Incident incident = new Incident(
                "Medical emergency",
                "Vijayawada",
                "HIGH",
                "REPORTED",
                "Medical"
        );

        when(incidentRepository.findById(1L))
                .thenReturn(Optional.of(incident));

        Incident result =
                incidentService.getIncidentById(1L);

        assertEquals("Medical emergency",
                result.getDescription());
    }

    // Test 3: Incident not found
    @Test
    void testIncidentNotFound() {

        when(incidentRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                RuntimeException.class,
                () -> incidentService.getIncidentById(99L)
        );
    }

    // Test 4: Successful automatic resource allocation
    @Test
    void testAutomaticResourceAllocation() {

        Incident incident = new Incident(
                "Fire accident",
                "Vijayawada",
                "HIGH",
                "REPORTED",
                "Fire"
        );

        when(incidentRepository.findById(1L))
                .thenReturn(Optional.of(incident));

        when(responseClient.getResponsesByIncident(1L))
                .thenReturn(List.of());

        Map<String, Object> availableResource = Map.of(
                "id", 1L,
                "name", "Vijayawada Fire Rescue Team",
                "type", "FIRE_TRUCK",
                "status", "AVAILABLE"
        );

        when(resourceClient.getAvailableResourcesByType("FIRE_TRUCK"))
        .thenReturn(List.of(availableResource));

        Map<String, Object> assignedResource = Map.of(
                "id", 1L,
                "name", "Vijayawada Fire Rescue Team",
                "type", "FIRE_TRUCK",
                "status", "ASSIGNED"
        );

        when(resourceClient.assignResource(1L))
                .thenReturn(assignedResource);

        Map<String, Object> savedResponse = Map.of(
                "incidentId", 1L,
                "resourceId", 1L,
                "responseType", "FIRE_TRUCK",
                "assignedTeam", "Vijayawada Fire Rescue Team",
                "status", "ASSIGNED",
                "id", 1L
        );

        when(responseClient.createResponse(anyMap()))
                .thenReturn(savedResponse);

        Map<String, Object> result =
                incidentService.allocateResourceAutomatically(1L);

        assertEquals("ASSIGNED", result.get("status"));
        assertEquals("FIRE_TRUCK", result.get("responseType"));

        verify(resourceClient).assignResource(1L);
        verify(responseClient).createResponse(anyMap());
        verify(incidentRepository).save(incident);
    }

    // Test 5: No available resource
    @Test
    void testNoAvailableResource() {

        Incident incident = new Incident(
                "Fire accident",
                "Vijayawada",
                "HIGH",
                "REPORTED",
                "Fire"
        );

        when(incidentRepository.findById(1L))
                .thenReturn(Optional.of(incident));

        when(responseClient.getResponsesByIncident(1L))
                .thenReturn(List.of());

        when(resourceClient.getAvailableResourcesByType("FIRE_TRUCK"))
        .thenReturn(List.of());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> incidentService.allocateResourceAutomatically(1L)
        );

        assertTrue(exception.getMessage()
                .contains("No available resource found"));

        verify(resourceClient, never()).assignResource(anyLong());
        verify(responseClient, never()).createResponse(anyMap());
    }
}