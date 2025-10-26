package com.example.admin_back.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RuleCreateDto {
    @NotNull
    private String name;
    @NotNull
    private Integer priority;
    @NotNull
    private RecommendedAction recommendedAction;
    @NotNull
    private AbstractConditionDto condition;
    @Builder.Default
    private Boolean isActive = true;
}