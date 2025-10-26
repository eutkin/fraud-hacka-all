package com.example.admin_back.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class ConditionNodeEntity extends AbstractConditionEntity {

    private String logic; // "AND" или "OR"

    private List<AbstractConditionEntity> children = new ArrayList<>();

    @JsonCreator
    public ConditionNodeEntity(
            @JsonProperty("id") UUID id,
            @JsonProperty("logic") String logic,
            @JsonProperty("children") List<AbstractConditionEntity> children) {
        super.setId(id);
        this.logic = logic;
        this.children = children != null ? children : new ArrayList<>();
    }
}