package com.example.admin_back.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RuleStatusUpdateDto {
    @NotNull(message = "isActive cannot be null")
    private Boolean isActive;
}
