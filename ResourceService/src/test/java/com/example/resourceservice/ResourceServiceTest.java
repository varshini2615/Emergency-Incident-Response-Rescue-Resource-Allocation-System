package com.example.resourceservice;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.example.resourceservice.entity.Resource;
import com.example.resourceservice.repository.ResourceRepository;
import com.example.resourceservice.service.ResourceService;

class ResourceServiceTest {

    @Mock
    private ResourceRepository resourceRepository;

    @InjectMocks
    private ResourceService resourceService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // Test 1: Get all resources
    @Test
    void testGetAllResources() {

        Resource resource = new Resource(
                "Fire Rescue Team",
                "FIRE_TRUCK",
                "Vijayawada",
                2,
                "AVAILABLE"
        );

        when(resourceRepository.findAll())
                .thenReturn(List.of(resource));

        List<Resource> result = resourceService.getAllResources();

        assertEquals(1, result.size());
        assertEquals("Fire Rescue Team", result.get(0).getName());

        verify(resourceRepository).findAll();
    }

    // Test 2: Create a resource
    @Test
    void testCreateResource() {

        Resource resource = new Resource(
                "Ambulance Team",
                "AMBULANCE",
                "Vijayawada",
                1,
                "AVAILABLE"
        );

        when(resourceRepository.save(resource))
                .thenReturn(resource);

        Resource result = resourceService.createResource(resource);

        assertEquals("Ambulance Team", result.getName());
        assertEquals("AVAILABLE", result.getStatus());

        verify(resourceRepository).save(resource);
    }

    // Test 3: Get resource by ID
    @Test
    void testGetResourceById() {

        Resource resource = new Resource(
                "Fire Rescue Team",
                "FIRE_TRUCK",
                "Vijayawada",
                2,
                "AVAILABLE"
        );

        when(resourceRepository.findById(1L))
                .thenReturn(Optional.of(resource));

        Resource result = resourceService.getResourceById(1L);

        assertEquals("Fire Rescue Team", result.getName());
    }

    // Test 4: Resource not found
    @Test
    void testResourceNotFound() {

        when(resourceRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                RuntimeException.class,
                () -> resourceService.getResourceById(99L)
        );
    }

    // Test 5: Assign an available resource
    @Test
    void testAssignResource() {

        Resource resource = new Resource(
                "Fire Rescue Team",
                "FIRE_TRUCK",
                "Vijayawada",
                2,
                "AVAILABLE"
        );

        when(resourceRepository.findById(1L))
                .thenReturn(Optional.of(resource));

        when(resourceRepository.save(resource))
                .thenReturn(resource);

        Resource result = resourceService.assignResource(1L);

        assertEquals("ASSIGNED", result.getStatus());

        verify(resourceRepository).save(resource);
    }

    // Test 6: Reject an already assigned resource
    @Test
    void testAssignUnavailableResource() {

        Resource resource = new Resource(
                "Fire Rescue Team",
                "FIRE_TRUCK",
                "Vijayawada",
                2,
                "ASSIGNED"
        );

        when(resourceRepository.findById(1L))
                .thenReturn(Optional.of(resource));

        assertThrows(
                RuntimeException.class,
                () -> resourceService.assignResource(1L)
        );

        verify(resourceRepository, never()).save(any(Resource.class));
    }
}