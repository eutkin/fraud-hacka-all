package com.example.admin_back.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.hibernate.validator.constraints.Length;


@AllArgsConstructor
@Data
@Builder
public class CorrelationCreateDto {

    @Length(min = 5, message = "{correlation.name.length}")
    private String name;
    private CalculationFunction calculationFunction;
    private String corrAttribute;
    private Integer timeWindowSeconds;
    private AbstractConditionDto historyFilter;
}