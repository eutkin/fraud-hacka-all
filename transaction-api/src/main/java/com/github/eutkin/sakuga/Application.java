package com.github.eutkin.sakuga;

import io.micronaut.runtime.Micronaut;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.info.*;

@OpenAPIDefinition(
        info = @Info(
                title = "transaction-api",
                version = "0.1.0"
        )
)
public class Application {

    public static void main(String[] args) {
        Micronaut.build(args).eagerInitSingletons(true).mainClass(Application.class).start();
    }
}
