
package com.example.incidentservice.client;

import java.util.List;
import java.util.Map;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

@FeignClient(name = "RESOURCE-SERVICE")
public interface ResourceClient {

    @GetMapping("/resources/available/{type}")
    List<Map<String, Object>> getAvailableResourcesByType(
            @PathVariable("type") String type);

    @PutMapping("/resources/{id}/assign")
    Map<String, Object> assignResource(
            @PathVariable("id") Long id);
}
