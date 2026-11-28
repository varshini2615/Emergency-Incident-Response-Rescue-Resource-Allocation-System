package com.example.incidentservice.client;

import java.util.List;
import java.util.Map;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "RESPONSE-SERVICE")
public interface ResponseClient {

    @PostMapping("/responses")
    Map<String, Object> createResponse(
            @RequestBody Map<String, Object> response);

    @GetMapping("/responses/incident/{incidentId}")
    List<Map<String, Object>> getResponsesByIncident(
            @PathVariable("incidentId") Long incidentId);
}