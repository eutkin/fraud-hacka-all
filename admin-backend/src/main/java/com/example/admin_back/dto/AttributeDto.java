package com.example.admin_back.dto;


import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class AttributeDto {
    @NotNull
    private String name;
    @NotNull
    private String type;
    @NotNull
    private Boolean corr;
    @NotNull
    private String group;
}