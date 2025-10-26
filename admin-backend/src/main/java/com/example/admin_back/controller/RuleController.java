package com.example.admin_back.controller;

import com.example.admin_back.dto.*;
import com.example.admin_back.entity.RuleHistoryEntity;
import com.example.admin_back.service.RuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
@Slf4j
@Tag(name = "Rule", description = "Модуль правил")
public class RuleController {

    private final RuleService ruleService;

    @GetMapping("/rules")
    @Operation(summary = "Получить список правил")
    public ResponseEntity<List<RuleDto>> getAll(
            @RequestParam(required = false) Boolean active) {
        if (active != null) {
            return ResponseEntity.ok(ruleService.getByStatus(active));
        }
        return ResponseEntity.ok(ruleService.getAll());
    }

    @GetMapping("/rules/active")
    @Operation(summary = "Получить список активных правил")
    public ResponseEntity<List<RuleDto>> getActiveRules() {
        return ResponseEntity.ok(ruleService.getActiveRules());
    }

    @PostMapping("/rules")
    @Operation(summary = "Создать новое правило")
    public ResponseEntity<RuleDto> create(@Valid @RequestBody RuleCreateDto dto) {
        log.info("Income POST request to create rule: {}", dto);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .contentType(MediaType.APPLICATION_JSON)
                .body(ruleService.create(dto));
    }

    @DeleteMapping("/rules/{id}")
    @Operation(summary = "Удалить правило по ID")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("ID cannot be null");
        }
        ruleService.delete(id);
    }

    @GetMapping("/rules/{id}")
    @Operation(summary = "Получить правило по ID")
    public ResponseEntity<RuleDto> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ruleService.getById(id));
    }

    @PatchMapping("/rules/{id}")
    @Operation(summary = "Обновить правило по ID")
    public ResponseEntity<RuleDto> update(@PathVariable UUID id, @Valid @RequestBody RuleUpdateDto dto) {
        return ResponseEntity.ok(ruleService.update(id, dto));
    }

    @PatchMapping("/rules/{id}/status")
    @Operation(summary = "Включить/выключить правило")
    public ResponseEntity<RuleDto> updateStatus(@PathVariable UUID id, @Valid @RequestBody RuleStatusUpdateDto dto) {
        log.info("Income PATCH request to update rule status: id={}, isActive={}", id, dto.getIsActive());
        return ResponseEntity.ok(ruleService.updateStatus(id, dto));
    }

    @GetMapping("/rules/{id}/history")
    @Operation(summary = "Получить историю изменений правила по ID")
    public ResponseEntity<List<RuleHistoryEntity>> getRuleHistory(@PathVariable UUID id) {
        return ResponseEntity.ok(ruleService.getRuleHistory(id));
    }
    @GetMapping("/rules/history")
    @Operation(summary = "Получить историю изменений правила по ID")
    public ResponseEntity<List<RuleHistoryEntity>> getAllRuleHistory() {
        return ResponseEntity.ok(ruleService.getAllRuleHistory());
    }

    @GetMapping("/rules/history/{ruleNumber}")
    @Operation(summary = "Получить историю изменений правила по номеру")
    public ResponseEntity<List<RuleHistoryEntity>> getRuleHistoryByNumber(@PathVariable Integer ruleNumber) {
        return ResponseEntity.ok(ruleService.getRuleHistoryByNumber(ruleNumber));
    }
}