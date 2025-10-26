package com.github.eutkin.sakuga;

import io.micronaut.context.DefaultApplicationContextBuilder;

public class EagerSingletonContextBuilder extends DefaultApplicationContextBuilder {

    public EagerSingletonContextBuilder() {
        eagerInitSingletons(true);
    }
}
