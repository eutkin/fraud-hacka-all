package com.example.admin_back.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@AllArgsConstructor
@Data
public class RuleDto {
    private UUID id;
    @NotNull
    private String name;
    @NotNull
    private Integer priority;
    @NotNull
    private RecommendedAction recommendedAction;
    @NotNull
    private AbstractConditionDto condition;
    @NotNull
    private Integer number;
    @NotNull
    private Boolean isActive;
    @NotNull
    private LocalDateTime createdAt;
    @NotNull
    private LocalDateTime updatedAt;
}