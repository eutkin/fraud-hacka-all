package com.example.admin_back.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ConditionNodeDto extends AbstractConditionDto {
    @NotNull
    private String logic;
    @NotNull
    private List<AbstractConditionDto> children;


}
