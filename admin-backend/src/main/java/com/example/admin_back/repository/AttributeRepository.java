package com.example.admin_back.repository;

import com.example.admin_back.entity.AttributeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AttributeRepository extends JpaRepository<AttributeEntity, UUID> {

    List<AttributeEntity> findByCorrTrue();

    List<AttributeEntity> findByCorr(Boolean corr);
}