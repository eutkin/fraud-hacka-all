package com.example.admin_back.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@AllArgsConstructor
@Data
public class CorrelationFunctionDto {
    private UUID id;
    private String name;
}