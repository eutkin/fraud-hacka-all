package com.example.admin_back.repository;

import com.example.admin_back.entity.CorrelationFunctionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface CorrelationFunctionRepository extends JpaRepository<CorrelationFunctionEntity, UUID> {
}