package com.example.admin_back.controller;

import com.example.admin_back.dto.CorrelationCreateDto;
import com.example.admin_back.dto.CorrelationDto;
import com.example.admin_back.dto.CorrelationFunctionDto;
import com.example.admin_back.dto.CorrelationUpdateDto; // Нужно добавить
import com.example.admin_back.service.CorrelationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Correlation", description = "Модуль корреляций")
public class CorrelationController {

    private final CorrelationService correlationService;

    @GetMapping("/correlations")
    @Operation(summary = "Получить список корреляций")
    public ResponseEntity<List<CorrelationDto>> getAll() {
        return ResponseEntity.ok(correlationService.getAll());
    }

    @PostMapping("/correlations")
    @Operation(summary = "Создать новую корреляцию")
    public ResponseEntity<CorrelationDto> create(@Valid @RequestBody CorrelationCreateDto dto) {
        return ResponseEntity.
                status(HttpStatus.CREATED)
                .contentType(MediaType.APPLICATION_JSON)
                .body(correlationService.create(dto));
    }

    @DeleteMapping("/correlations/{id}")
    @Operation(summary = "Удалить корреляцию по ID") // Добавьте аннотацию
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        correlationService.delete(id);
    }

    @GetMapping("/correlations/{id}")
    @Operation(summary = "Получить корреляцию по ID") // Добавьте аннотацию
    public ResponseEntity<CorrelationDto> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(correlationService.getById(id));
    }

    @PatchMapping("/correlations/{id}")
    @Operation(summary = "Обновить корреляцию по ID")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void update(@PathVariable UUID id, @Valid @RequestBody CorrelationUpdateDto dto) {
        correlationService.update(id, dto);
    }

    @GetMapping("/correlation_functions")
    @Operation(summary = "Получить список доступных функций корреляции") // Добавьте аннотацию
    public ResponseEntity<List<CorrelationFunctionDto>> getFunctions() {
        return ResponseEntity.ok(correlationService.getFunctions());
    }
}