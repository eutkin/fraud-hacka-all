package com.example.admin_back.repository;

import com.example.admin_back.entity.CorrelationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface CorrelationRepository extends JpaRepository<CorrelationEntity, UUID> {
}