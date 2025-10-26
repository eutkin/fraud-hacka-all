package com.github.eutkin.sakuga.domain;


import com.github.eutkin.sakuga.domain.tree.ConditionNode;
import io.micronaut.serde.annotation.Serdeable;

@Serdeable
public record Rule(
        String id,
        Integer number,
        String name,
        int priority,
        RecommendedAction recommendedAction,
        ConditionNode condition
) {}