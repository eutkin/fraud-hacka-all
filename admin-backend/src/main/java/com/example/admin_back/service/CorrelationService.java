package com.example.admin_back.service;

import com.example.admin_back.dto.CorrelationCreateDto;
import com.example.admin_back.dto.CorrelationDto;
import com.example.admin_back.dto.CorrelationFunctionDto;
import com.example.admin_back.dto.CorrelationUpdateDto;

import java.util.List;
import java.util.UUID;

public interface CorrelationService {
    List<CorrelationDto> getAll();

    CorrelationDto getById(UUID id);

    CorrelationDto create(CorrelationCreateDto dto);

    void update(UUID id, CorrelationUpdateDto dto);

    void delete(UUID id);

    List<CorrelationFunctionDto> getFunctions();
}