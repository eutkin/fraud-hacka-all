package com.example.admin_back.dto;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Setter
@Getter
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = ConditionNodeDto.class, name = "node"),
        @JsonSubTypes.Type(value = ConditionLeafDto.class, name = "leaf")
})
public abstract class AbstractConditionDto {
    @NotNull(message = "id.not.null")
    private UUID id = UUID.randomUUID();

}