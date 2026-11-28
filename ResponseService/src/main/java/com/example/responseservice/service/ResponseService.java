package com.example.responseservice.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.responseservice.entity.Response;
import com.example.responseservice.repository.ResponseRepository;

@Service
public class ResponseService {

    private final ResponseRepository responseRepository;

    public ResponseService(ResponseRepository responseRepository) {
        this.responseRepository = responseRepository;
    }

    public Response createResponse(Response response) {

        List<Response> existingResponses =
                responseRepository.findByIncidentId(response.getIncidentId());

        if (!existingResponses.isEmpty()) {
            return existingResponses.get(0);
        }

        response.setId(null);

        if (response.getStatus() == null || response.getStatus().isBlank()) {
            response.setStatus("ASSIGNED");
        }

        return responseRepository.save(response);
    }

    public List<Response> getAllResponses() {
        return responseRepository.findAll();
    }

    public Response getResponseById(Long id) {
        return responseRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Response not found with ID: " + id));
    }

    public Response updateResponse(Long id, Response updatedResponse) {
        Response existing = getResponseById(id);

        existing.setIncidentId(updatedResponse.getIncidentId());
        existing.setResourceId(updatedResponse.getResourceId());
        existing.setResponseType(updatedResponse.getResponseType());
        existing.setAssignedTeam(updatedResponse.getAssignedTeam());
        existing.setStatus(updatedResponse.getStatus());

        return responseRepository.save(existing);
    }

    public void deleteResponse(Long id) {
        Response response = getResponseById(id);
        responseRepository.delete(response);
    }

    public List<Response> getResponsesByIncident(Long incidentId) {
        return responseRepository.findByIncidentId(incidentId);
    }

    public List<Response> getResponsesByResource(Long resourceId) {
        return responseRepository.findByResourceId(resourceId);
    }
}