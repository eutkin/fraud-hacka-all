package com.example.admin_back.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class ConditionLeafEntity extends AbstractConditionEntity {

    private String leftOperand;

    private String operator;

    private String rightOperand;

    @JsonCreator
    public ConditionLeafEntity(
            @JsonProperty("id") UUID id,
            @JsonProperty("leftOperand") String leftOperand,
            @JsonProperty("operator") String operator,
            @JsonProperty("rightOperand") String rightOperand) {
        super.setId(id);
        this.leftOperand = leftOperand;
        this.operator = operator;
        this.rightOperand = rightOperand;
    }
}