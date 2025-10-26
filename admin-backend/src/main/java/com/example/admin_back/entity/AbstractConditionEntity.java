package com.example.admin_back.entity;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = ConditionLeafEntity.class, name = "leaf"),
        @JsonSubTypes.Type(value = ConditionNodeEntity.class, name = "node")
})
public abstract class AbstractConditionEntity {
    private UUID id;
}