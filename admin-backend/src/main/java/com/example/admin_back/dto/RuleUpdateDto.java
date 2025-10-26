package com.example.admin_back.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class RuleUpdateDto {
    @NotNull
    private String name;
    @NotNull
    private Integer priority;
    @NotNull
    private AbstractConditionDto condition;

    private Boolean isActive;
}