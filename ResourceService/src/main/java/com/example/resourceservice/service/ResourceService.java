package com.example.resourceservice.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.resourceservice.entity.Resource;
import com.example.resourceservice.repository.ResourceRepository;

@Service
public class ResourceService {

    private final ResourceRepository resourceRepository;

    public ResourceService(ResourceRepository resourceRepository) {
        this.resourceRepository = resourceRepository;
    }

    public Resource createResource(Resource resource) {
        resource.setId(null);
        if (resource.getStatus() == null || resource.getStatus().isBlank()) {
            resource.setStatus("AVAILABLE");
        }
        return resourceRepository.save(resource);
    }

    public List<Resource> getAllResources() {
        return resourceRepository.findAll();
    }

    public Resource getResourceById(Long id) {
        return resourceRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Resource not found with ID: " + id));
    }

    public Resource updateResource(Long id, Resource updatedResource) {
        Resource existing = getResourceById(id);

        existing.setName(updatedResource.getName());
        existing.setType(updatedResource.getType());
        existing.setLocation(updatedResource.getLocation());
        existing.setQuantity(updatedResource.getQuantity());
        existing.setStatus(updatedResource.getStatus());

        return resourceRepository.save(existing);
    }

    public Resource assignResource(Long id) {
        Resource resource = getResourceById(id);

        if (!"AVAILABLE".equalsIgnoreCase(resource.getStatus())) {
            throw new RuntimeException("Resource is not available for assignment");
        }

        resource.setStatus("ASSIGNED");
        return resourceRepository.save(resource);
    }

    public void deleteResource(Long id) {
        Resource resource = getResourceById(id);
        resourceRepository.delete(resource);
    }

    public List<Resource> getAvailableResources() {
        return resourceRepository.findByStatus("AVAILABLE");
    }

    public List<Resource> getAvailableResourcesByType(String type) {
        return resourceRepository.findByTypeAndStatus(type, "AVAILABLE");
    }
}