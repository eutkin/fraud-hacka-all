package com.github.eutkin.sakuga.domain;

import io.micronaut.serde.annotation.Serdeable;

@Serdeable
public enum RecommendedAction {
    ALLOW,
    DENY,
    REVIEW

}
