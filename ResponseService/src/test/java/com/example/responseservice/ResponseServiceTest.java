package com.example.responseservice;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.example.responseservice.entity.Response;
import com.example.responseservice.repository.ResponseRepository;
import com.example.responseservice.service.ResponseService;

class ResponseServiceTest {

    @Mock
    private ResponseRepository responseRepository;

    @InjectMocks
    private ResponseService responseService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // Test 1: Get all responses
    @Test
    void testGetAllResponses() {

        Response response = new Response(
                1L, 1L, "FIRE_TRUCK",
                "Vijayawada Fire Rescue Team", "ASSIGNED"
        );

        when(responseRepository.findAll())
                .thenReturn(List.of(response));

        List<Response> result = responseService.getAllResponses();

        assertEquals(1, result.size());
        assertEquals("FIRE_TRUCK", result.get(0).getResponseType());

        verify(responseRepository).findAll();
    }

    // Test 2: Create a response
    @Test
    void testCreateResponse() {

        Response response = new Response(
                1L, 1L, "FIRE_TRUCK",
                "Vijayawada Fire Rescue Team", "ASSIGNED"
        );

        when(responseRepository.findByIncidentId(1L))
                .thenReturn(List.of());

        when(responseRepository.save(response))
                .thenReturn(response);

        Response result = responseService.createResponse(response);

        assertEquals(1L, result.getIncidentId());
        assertEquals("ASSIGNED", result.getStatus());

        verify(responseRepository).save(response);
    }

    // Test 3: Get response by ID
    @Test
    void testGetResponseById() {

        Response response = new Response(
                1L, 1L, "FIRE_TRUCK",
                "Vijayawada Fire Rescue Team", "ASSIGNED"
        );

        when(responseRepository.findById(1L))
                .thenReturn(Optional.of(response));

        Response result = responseService.getResponseById(1L);

        assertEquals("FIRE_TRUCK", result.getResponseType());
    }

    // Test 4: Response not found
    @Test
    void testResponseNotFound() {

        when(responseRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                RuntimeException.class,
                () -> responseService.getResponseById(99L)
        );
    }

    // Test 5: Get responses by incident ID
    @Test
    void testGetResponsesByIncident() {

        Response response = new Response(
                1L, 1L, "FIRE_TRUCK",
                "Vijayawada Fire Rescue Team", "ASSIGNED"
        );

        when(responseRepository.findByIncidentId(1L))
                .thenReturn(List.of(response));

        List<Response> result =
                responseService.getResponsesByIncident(1L);

        assertEquals(1, result.size());

        verify(responseRepository).findByIncidentId(1L);
    }

    // Test 6: Get responses by resource ID
    @Test
    void testGetResponsesByResource() {

        Response response = new Response(
                1L, 1L, "FIRE_TRUCK",
                "Vijayawada Fire Rescue Team", "ASSIGNED"
        );

        when(responseRepository.findByResourceId(1L))
                .thenReturn(List.of(response));

        List<Response> result =
                responseService.getResponsesByResource(1L);

        assertEquals(1, result.size());

        verify(responseRepository).findByResourceId(1L);
    }
}