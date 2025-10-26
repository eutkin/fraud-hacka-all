package com.example.admin_back.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;


@AllArgsConstructor
@Data
public class CorrelationUpdateDto {
    @NotNull
    private String name;
    @NotNull
    private CalculationFunction calculationFunction;
    private Integer timeWindowSeconds;
    private AbstractConditionDto historyFilter;
}