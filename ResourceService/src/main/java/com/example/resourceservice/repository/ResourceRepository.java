package com.example.resourceservice.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.resourceservice.entity.Resource;

public interface ResourceRepository extends JpaRepository<Resource, Long> {

    List<Resource> findByStatus(String status);

    List<Resource> findByTypeAndStatus(String type, String status);
}