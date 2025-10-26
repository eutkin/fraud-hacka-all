package com.example.admin_back.controller;

import com.example.admin_back.dto.AttributeDto;
import com.example.admin_back.service.AttributeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/attributes")
@Tag(name = "Attribute", description = "Модуль атрибутов")
public class AttributeController {

    private final AttributeService attributeService;

    public AttributeController(AttributeService attributeService) {
        this.attributeService = attributeService;
    }

    @GetMapping
    @Operation(summary = "Получить список атрибутов")
    public ResponseEntity<List<AttributeDto>> getAttributes(
            @Parameter(description = "Если true, то вернуть только корреляционные атрибуты")
            @RequestParam(required = false, defaultValue = "false") Boolean corr) {
        return ResponseEntity.ok(attributeService.getAttributes(corr));
    }
}
