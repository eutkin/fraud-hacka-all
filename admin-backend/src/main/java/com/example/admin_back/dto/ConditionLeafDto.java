package com.example.admin_back.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ConditionLeafDto extends AbstractConditionDto {
    @NotNull
    private String leftOperand;
    @NotNull
    private String operator;
    @NotNull
    private String rightOperand;

}