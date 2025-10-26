package com.example.admin_back.service.impl;

import com.example.admin_back.dto.CorrelationCreateDto;
import com.example.admin_back.dto.CorrelationDto;
import com.example.admin_back.dto.CorrelationFunctionDto;
import com.example.admin_back.dto.CorrelationUpdateDto;
import com.example.admin_back.entity.CorrelationEntity;
import com.example.admin_back.entity.CorrelationFunctionEntity;
import com.example.admin_back.mapper.CorrelationMapper;
import com.example.admin_back.mapper.ConditionMapper;
import com.example.admin_back.repository.CorrelationRepository;
import com.example.admin_back.repository.CorrelationFunctionRepository;
import com.example.admin_back.service.CorrelationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CorrelationServiceImpl implements CorrelationService {

    private final CorrelationRepository correlationRepository;
    private final CorrelationFunctionRepository correlationFunctionRepository;
    private final CorrelationMapper correlationMapper;
    private final ConditionMapper conditionMapper; // Добавляем ConditionMapper

    @Override
    @Transactional(readOnly = true)
    public List<CorrelationDto> getAll() {
        return correlationMapper.toDtoList(correlationRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public CorrelationDto getById(UUID id) {
        CorrelationEntity entity = correlationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Correlation not found"));
        return correlationMapper.toDto(entity);
    }

    @Override
    public CorrelationDto create(CorrelationCreateDto dto) {
        CorrelationEntity entity = correlationMapper.toEntity(dto);
        CorrelationEntity saved = correlationRepository.save(entity);
        return correlationMapper.toDto(saved);
    }

    @Override
    public void update(UUID id, CorrelationUpdateDto dto) {
        CorrelationEntity entity = correlationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Correlation not found"));

        entity.setName(dto.getName());
        entity.setCalculationFunction(dto.getCalculationFunction().name());
        entity.setTimeWindowSeconds(dto.getTimeWindowSeconds());

        if (dto.getHistoryFilter() != null) {
            entity.setHistoryFilter(conditionMapper.toEntity(dto.getHistoryFilter()));
        }

        correlationRepository.save(entity);
    }

    @Override
    public void delete(UUID id) {
        correlationRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CorrelationFunctionDto> getFunctions() {
        List<CorrelationFunctionEntity> entities = correlationFunctionRepository.findAll();
        return correlationMapper.toFunctionDtoList(entities);
    }
}