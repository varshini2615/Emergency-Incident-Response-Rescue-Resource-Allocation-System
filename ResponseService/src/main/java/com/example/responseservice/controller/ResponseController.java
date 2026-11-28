package com.example.responseservice.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.responseservice.entity.Response;
import com.example.responseservice.service.ResponseService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/responses")
public class ResponseController {

    private final ResponseService responseService;

    public ResponseController(ResponseService responseService) {
        this.responseService = responseService;
    }

    @PostMapping
    public ResponseEntity<Response> createResponse(
            @Valid @RequestBody Response response) {
        Response saved = responseService.createResponse(response);

        if (saved.getId() == null) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping
    public ResponseEntity<List<Response>> getAllResponses() {
        return ResponseEntity.ok(responseService.getAllResponses());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Response> getResponseById(@PathVariable Long id) {
        return ResponseEntity.ok(responseService.getResponseById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Response> updateResponse(
            @PathVariable Long id,
            @Valid @RequestBody Response response) {
        return ResponseEntity.ok(
                responseService.updateResponse(id, response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteResponse(@PathVariable Long id) {
        responseService.deleteResponse(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/incident/{incidentId}")
    public ResponseEntity<List<Response>> getResponsesByIncident(
            @PathVariable Long incidentId) {
        return ResponseEntity.ok(
                responseService.getResponsesByIncident(incidentId));
    }

    @GetMapping("/resource/{resourceId}")
    public ResponseEntity<List<Response>> getResponsesByResource(
            @PathVariable Long resourceId) {
        return ResponseEntity.ok(
                responseService.getResponsesByResource(resourceId));
    }
}