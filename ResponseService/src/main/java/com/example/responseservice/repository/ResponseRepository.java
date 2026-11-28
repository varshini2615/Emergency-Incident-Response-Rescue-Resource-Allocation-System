package com.example.responseservice.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.responseservice.entity.Response;

public interface ResponseRepository extends JpaRepository<Response, Long> {

    List<Response> findByIncidentId(Long incidentId);

    List<Response> findByResourceId(Long resourceId);
}