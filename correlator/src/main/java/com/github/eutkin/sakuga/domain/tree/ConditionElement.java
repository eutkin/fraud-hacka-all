package com.github.eutkin.sakuga.domain.tree;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import io.micronaut.serde.annotation.Serdeable;

@Serdeable
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = ConditionNode.class, name = "node"),
        @JsonSubTypes.Type(value = ConditionLeaf.class, name = "leaf")
})
public interface ConditionElement {
}
