package com.example.admin_back.service.impl;

import com.example.admin_back.dto.*;
import com.example.admin_back.entity.RuleEntity;
import com.example.admin_back.entity.RuleHistoryEntity;
import com.example.admin_back.mapper.RuleMapper;
import com.example.admin_back.repository.RuleHistoryRepository;
import com.example.admin_back.repository.RuleRepository;
import com.example.admin_back.service.RuleService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RuleServiceImpl implements RuleService {

    private final RuleRepository ruleRepository;
    private final RuleHistoryRepository ruleHistoryRepository;
    private final RuleMapper ruleMapper;

    @Override
    public List<RuleDto> getAll() {
        var rules = ruleRepository.findAll(Sort.by(Sort.Direction.ASC, "priority"));
        return ruleMapper.toDtoList(rules);
    }

    @Override
    public List<RuleDto> getActiveRules() {
        var rules = ruleRepository.findByIsActiveTrue(Sort.by(Sort.Direction.ASC, "priority"));
        return ruleMapper.toDtoList(rules);
    }

    @Override
    public List<RuleDto> getByStatus(Boolean isActive) {
        if (isActive == null) {
            return getAll();
        }
        var rules = ruleRepository.findByIsActive(isActive, Sort.by(Sort.Direction.ASC, "priority"));
        return ruleMapper.toDtoList(rules);
    }

    @Override
    public RuleDto getById(UUID id) {
        RuleEntity entity = ruleRepository.findById(id).orElseThrow(() -> new RuntimeException("Rule not found"));
        return ruleMapper.toDto(entity);
    }

    @Override
    @Transactional
    public RuleDto create(RuleCreateDto dto) {
        Integer newPriority = dto.getPriority();
        ruleRepository.incrementPriorityFrom(newPriority);

        RuleEntity entity = ruleMapper.toEntity(dto);
        entity.setId(UUID.randomUUID());
        entity.setNumber(generateRuleNumber());

        if (entity.getIsActive() == null) {
            entity.setIsActive(true);
        }

        RuleEntity savedEntity = ruleRepository.save(entity);
        saveToHistory(savedEntity, RuleHistoryEntity.OperationType.CREATED);

        return ruleMapper.toDto(savedEntity);
    }

    @Override
    @Transactional
    public RuleDto update(UUID id, RuleUpdateDto dto) {
        RuleEntity entity = ruleRepository.findById(id).orElseThrow(() -> new RuntimeException("Rule not found"));
        Boolean currentIsActive = entity.getIsActive();

        ruleMapper.updateEntityFromDto(dto, entity);
        if (dto.getIsActive() == null) {
            entity.setIsActive(currentIsActive);
        }
        RuleEntity updated = ruleRepository.save(entity);
        saveToHistory(updated, RuleHistoryEntity.OperationType.UPDATED);

        return ruleMapper.toDto(updated);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        RuleEntity entity = ruleRepository.findById(id).orElseThrow(() -> new RuntimeException("Rule not found"));

        saveToHistory(entity, RuleHistoryEntity.OperationType.DELETED);
        ruleRepository.deleteById(id);
    }

    @Override
    @Transactional
    public RuleDto updateStatus(UUID id, RuleStatusUpdateDto dto) {
        RuleEntity entity = ruleRepository.findById(id).orElseThrow(() -> new RuntimeException("Rule not found"));

        entity.setIsActive(dto.getIsActive());
        RuleEntity updated = ruleRepository.save(entity);

        RuleHistoryEntity.OperationType operationType = dto.getIsActive() ? RuleHistoryEntity.OperationType.ACTIVATED : RuleHistoryEntity.OperationType.DEACTIVATED;
        saveToHistory(updated, operationType);

        return ruleMapper.toDto(updated);
    }

    @Override
    public List<RuleHistoryEntity> getRuleHistory(UUID ruleId) {
        return ruleHistoryRepository.findByRuleIdOrderByUpdatedAtDesc(ruleId);
    }

    @Override
    public List<RuleHistoryEntity> getRuleHistoryByNumber(Integer ruleNumber) {
        return ruleHistoryRepository.findByRuleNumberOrderByUpdatedAtDesc(ruleNumber);
    }

    @Override
    public List<RuleHistoryEntity> getAllRuleHistory() {
        return ruleHistoryRepository.findAll();
    }

    private Integer generateRuleNumber() {
        Optional<Integer> maxNumber = ruleRepository.findMaxNumber();
        return maxNumber.map(integer -> integer + 1).orElse(1);
    }

    private void saveToHistory(RuleEntity entity, RuleHistoryEntity.OperationType operationType) {
        RuleHistoryEntity historyEntity = RuleHistoryEntity.builder().ruleId(entity.getId()).ruleNumber(entity.getNumber()).name(entity.getName()).priority(entity.getPriority()).recommendedAction(entity.getRecommendedAction()).isActive(entity.getIsActive()).condition(entity.getCondition()).operationType(operationType).updatedAt(entity.getUpdatedAt()).build();

        ruleHistoryRepository.save(historyEntity);
    }
}