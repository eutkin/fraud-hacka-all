package com.example.admin_back.service;

import com.example.admin_back.dto.*;
import com.example.admin_back.entity.RuleHistoryEntity;

import java.util.List;
import java.util.UUID;

public interface RuleService {
    List<RuleDto> getAll();

    List<RuleDto> getActiveRules();

    List<RuleDto> getByStatus(Boolean isActive);

    RuleDto getById(UUID id);

    RuleDto create(RuleCreateDto dto);

    RuleDto update(UUID id, RuleUpdateDto dto);

    void delete(UUID id);

    RuleDto updateStatus(UUID id, RuleStatusUpdateDto dto);

    List<RuleHistoryEntity> getRuleHistory(UUID ruleId);

    List<RuleHistoryEntity> getRuleHistoryByNumber(Integer ruleNumber);

    List<RuleHistoryEntity> getAllRuleHistory();
}