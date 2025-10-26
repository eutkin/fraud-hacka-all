package com.example.admin_back.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import java.util.UUID;

@AllArgsConstructor
@Data
public class CorrelationDto {
    private UUID id;
    @NotNull
    private String name;
    @NotNull
    private CalculationFunction calculationFunction;
    @NotNull
    private String corrAttribute;
    private Integer timeWindowSeconds;
    private AbstractConditionDto historyFilter;
}