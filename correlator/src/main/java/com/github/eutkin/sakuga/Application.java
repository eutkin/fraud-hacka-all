package com.github.eutkin.sakuga;

import io.micronaut.runtime.Micronaut;

public class Application {

    public static void main(String[] args) {
        Micronaut
                .build(args)
                .bootstrapEnvironment(true)
                .eagerInitSingletons(true)
                .mainClass(Application.class)
                .start();
    }
}